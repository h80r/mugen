package eu.kanade.tachiyomi.ui.player

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import eu.kanade.domain.base.BasePreferences
import eu.kanade.domain.entries.anime.interactor.UpdateAnime
import eu.kanade.domain.source.anime.interactor.GetAnimeIncognitoState
import eu.kanade.domain.source.model.IncognitoPolicy
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.track.anime.interactor.TrackEpisode
import eu.kanade.domain.track.service.TrackPreferences
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.tachiyomi.data.download.anime.AnimeDownloadManager
import eu.kanade.tachiyomi.extension.anime.AnimeExtensionManager
import eu.kanade.tachiyomi.ui.player.layout.PlayerLayoutConfig
import eu.kanade.tachiyomi.ui.player.settings.GesturePreferences
import eu.kanade.tachiyomi.ui.player.settings.PlayerPreferences
import eu.kanade.tachiyomi.ui.player.settings.SubtitlePreferences
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.job
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import tachiyomi.core.common.preference.Preference
import tachiyomi.domain.achievement.repository.ActivityDataRepository
import tachiyomi.domain.download.service.DownloadPreferences
import tachiyomi.domain.entries.anime.interactor.GetAnime
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.history.anime.interactor.UpsertAnimeHistory
import tachiyomi.domain.items.episode.interactor.GetEpisodesByAnimeId
import tachiyomi.domain.items.episode.interactor.UpdateEpisode
import tachiyomi.domain.items.episode.model.Episode
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.source.anime.service.AnimeSourceManager
import tachiyomi.domain.track.anime.interactor.GetAnimeTracks
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.addSingleton
import uy.kohesive.injekt.api.fullType
import java.io.File

/** Watches the only episode of an anime to the end, then leaves the player. */
class PlayerIncognitoTest {

    @TempDir
    lateinit var tempDir: File

    private val updateEpisode = mockk<UpdateEpisode>(relaxed = true)
    private val upsertHistory = mockk<UpsertAnimeHistory>(relaxed = true)
    private val trackEpisode = mockk<TrackEpisode>(relaxed = true)
    private val updateAnime = mockk<UpdateAnime>(relaxed = true)
    private val downloadManager = mockk<AnimeDownloadManager>(relaxed = true)
    private val activityData = mockk<ActivityDataRepository>(relaxed = true)

    private val globalIncognito = MutableStateFlow(false)
    private val incognitoExtensions = MutableStateFlow(emptySet<String>())

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        mockkStatic(SystemClock::class)
        every { SystemClock.elapsedRealtime() } returns 1_000L
        Injekt.addSingleton(fullType<Application>(), mockk<Application>(relaxed = true))
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun `records and tracks with incognito off`() = runTest {
        watchToTheEnd(inLibrary = true, hasTracker = true)
        verifyRecorded(tracked = true)
    }

    @Test
    fun `records without calling the tracker when none is linked`() = runTest {
        watchToTheEnd(inLibrary = true, hasTracker = false)
        verifyRecorded(tracked = false)
    }

    @Test
    fun `records nothing in incognito with a tracker linked`() = runTest {
        globalIncognito.value = true
        watchToTheEnd(inLibrary = true, hasTracker = true)
        verifyNothingRecorded()
    }

    @Test
    fun `records nothing in incognito without a tracker`() = runTest {
        globalIncognito.value = true
        watchToTheEnd(inLibrary = true, hasTracker = false)
        verifyNothingRecorded()
    }

    @Test
    fun `records and tracks a library anime from an incognito extension`() = runTest {
        incognitoExtensions.value = setOf(EXTENSION)
        watchToTheEnd(inLibrary = true, hasTracker = true)
        verifyRecorded(tracked = true)
    }

    @Test
    fun `records nothing for an anime outside the library from an incognito extension`() = runTest {
        incognitoExtensions.value = setOf(EXTENSION)
        watchToTheEnd(inLibrary = false, hasTracker = true)
        verifyNothingRecorded()
    }

    @Test
    fun `follows incognito being switched on while watching`() = runTest {
        watchToTheEnd(inLibrary = true, hasTracker = true) { globalIncognito.value = true }
        verifyNothingRecorded()
    }

    private suspend fun watchToTheEnd(inLibrary: Boolean, hasTracker: Boolean, beforeTheEnd: () -> Unit = {}) {
        val viewModel = createViewModel(inLibrary, hasTracker)
        // There is no source to play from, so loading the video fails after the episode is set up.
        viewModel.init(ANIME_ID, EPISODE_ID, hostList = "", hostIndex = -1, vidIndex = -1)
        viewModel.currentEpisode.value?.id shouldBe EPISODE_ID
        viewModel.duration.value = 100f

        beforeTheEnd()
        viewModel.runAndJoin { updatePlayBackPos(95f) }
        viewModel.runAndJoin { saveCurrentEpisodeWatchingProgress() }
    }

    /** Runs [block] and waits for all the work it started, so that "nothing was saved" can be trusted. */
    private suspend fun PlayerViewModel.runAndJoin(block: PlayerViewModel.() -> Unit) {
        fun jobs(): Set<Job> = viewModelScope.coroutineContext.job.children.toSet()
        val before = jobs()
        block()
        while (true) {
            val started = jobs() - before
            if (started.isEmpty()) break
            started.forEach { it.join() }
        }
    }

    private fun verifyRecorded(tracked: Boolean) {
        coVerify {
            updateEpisode.await(match { it.id == EPISODE_ID && it.seen == true && it.lastSecondSeen == 95_000L })
        }
        coVerify { upsertHistory.await(match { it.episodeId == EPISODE_ID }) }
        coVerify(exactly = 1) { activityData.recordWatching(EPISODE_ID, any(), any()) }
        coVerify(exactly = 1) { downloadManager.enqueueEpisodesToDelete(any(), any()) }
        coVerify(exactly = if (tracked) 1 else 0) { trackEpisode.await(any(), ANIME_ID, 1.0, any()) }
    }

    private fun verifyNothingRecorded() {
        coVerify(exactly = 0) {
            updateEpisode.await(any())
            updateEpisode.awaitAll(any())
            upsertHistory.await(any())
            updateAnime.await(any())
            activityData.recordWatching(any(), any(), any())
            downloadManager.enqueueEpisodesToDelete(any(), any())
            trackEpisode.await(any(), any(), any(), any())
        }
    }

    private fun createViewModel(inLibrary: Boolean, hasTracker: Boolean): PlayerViewModel {
        val basePreferences = mockk<BasePreferences>(relaxed = true) {
            every { incognitoMode() } returns preference(globalIncognito)
            every { downloadedOnly() } returns preference(false)
        }
        val sourcePreferences = mockk<SourcePreferences> {
            every { incognitoPolicy() } returns preference(IncognitoPolicy.MANUAL_ONLY)
            every { incognitoAnimeExtensions() } returns preference(incognitoExtensions)
        }
        val extensionManager = mockk<AnimeExtensionManager> {
            every { getExtensionPackage(SOURCE_ID) } returns EXTENSION
            every { getExtensionPackageAsFlow(SOURCE_ID) } returns flowOf(EXTENSION)
            every { isNsfwForSource(SOURCE_ID) } returns false
            every { isNsfwForSourceAsFlow(SOURCE_ID) } returns flowOf(false)
        }
        val getAnime = mockk<GetAnime> {
            coEvery { await(ANIME_ID) } returns
                Anime.create().copy(id = ANIME_ID, source = SOURCE_ID, title = "Anime", favorite = inLibrary)
        }
        val getEpisodes = mockk<GetEpisodesByAnimeId> {
            coEvery { await(ANIME_ID) } returns listOf(
                Episode.create().copy(id = EPISODE_ID, animeId = ANIME_ID, name = "Episode 1", episodeNumber = 1.0),
            )
        }
        val getTracks = mockk<GetAnimeTracks> {
            coEvery { await(ANIME_ID) } returns if (hasTracker) listOf(mockk(relaxed = true)) else emptyList()
        }
        val playerPreferences = mockk<PlayerPreferences>(relaxed = true) {
            every { playerSpeed() } returns preference(1f)
            every { hideControls() } returns preference(false)
            every { playerLayoutConfig() } returns preference(PlayerLayoutConfig().toPreferenceValue())
            every { enableSkipIntro() } returns preference(true)
            every { autoSkipIntro() } returns preference(false)
            every { enableNetflixStyleIntroSkip() } returns preference(false)
            every { waitingTimeIntroSkip() } returns preference(5)
            every { showSystemStatusBar() } returns preference(false)
            every { showCustomButtons() } returns preference(false)
            every { progressPreference() } returns preference(0.85f)
        }
        val gesturePreferences = mockk<GesturePreferences> {
            every { skipLengthPreference() } returns preference(10)
            every { playerSmoothSeek() } returns preference(false)
            every { showSeekBar() } returns preference(false)
        }
        val activity = mockk<PlayerActivity>(relaxed = true) {
            every { cacheDir } returns tempDir
            every { audioManager } returns mockk(relaxed = true) {
                every { getStreamVolume(AudioManager.STREAM_MUSIC) } returns 0
            }
            every { getSystemService(Context.INPUT_METHOD_SERVICE) } returns mockk<InputMethodManager>(relaxed = true)
        }
        return PlayerViewModel(
            activity = activity,
            savedState = SavedStateHandle(),
            sourceManager = mockk<AnimeSourceManager>(relaxed = true) {
                every { isInitialized } returns MutableStateFlow(true)
            },
            downloadManager = downloadManager,
            imageSaver = mockk(relaxed = true),
            downloadPreferences = mockk<DownloadPreferences> {
                every { autoDownloadWhileWatching() } returns preference(0)
                every { removeAfterReadSlots() } returns preference(0)
            },
            trackPreferences = mockk<TrackPreferences>(relaxed = true) {
                every { autoUpdateTrack() } returns preference(true)
            },
            trackEpisode = trackEpisode,
            getAnime = getAnime,
            getNextEpisodes = mockk(relaxed = true),
            getEpisodesByAnimeId = getEpisodes,
            getAnimeCategories = mockk(relaxed = true),
            getTracks = getTracks,
            upsertHistory = upsertHistory,
            updateEpisode = updateEpisode,
            updateAnime = updateAnime,
            setAnimeViewerFlags = mockk(relaxed = true),
            playerPreferences = playerPreferences,
            gesturePreferences = gesturePreferences,
            subtitlePreferences = mockk<SubtitlePreferences> {
                every { preferredSubLanguages() } returns preference("")
                every { subtitleTranslationEnabled() } returns preference(false)
            },
            subtitleTranslationCoordinator = mockk(relaxed = true),
            networkHelper = mockk(relaxed = true),
            basePreferences = basePreferences,
            getCustomButtons = mockk(relaxed = true),
            trackSelect = mockk(relaxed = true),
            getIncognitoState = GetAnimeIncognitoState(basePreferences, sourcePreferences, extensionManager),
            libraryPreferences = mockk<LibraryPreferences>(relaxed = true) {
                every { markDuplicateSeenEpisodeAsSeen() } returns
                    preference(setOf(LibraryPreferences.MARK_DUPLICATE_EPISODE_SEEN_EXISTING))
            },
            preferenceStore = mockk(relaxed = true),
            uiPreferences = mockk<UiPreferences> {
                every { relativeTime() } returns preference(true)
                every { dateFormat() } returns preference("")
            },
            activityDataRepository = activityData,
            discoveryRepository = mockk(relaxed = true),
            decoderPreferences = mockk(relaxed = true) {
                every { tryHWDecoding() } returns preference(true)
                every { useZeroCopyHwdec() } returns preference(false)
            },
        )
    }

    private fun <T> preference(value: T): Preference<T> = preference(MutableStateFlow(value))

    private fun <T> preference(state: MutableStateFlow<T>): Preference<T> = mockk {
        every { get() } answers { state.value }
        every { changes() } returns state
    }

    private companion object {
        const val ANIME_ID = 1L
        const val EPISODE_ID = 10L
        const val SOURCE_ID = 5L
        const val EXTENSION = "extension.package"
    }
}
