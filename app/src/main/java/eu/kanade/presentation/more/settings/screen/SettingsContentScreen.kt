package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.LibraryStartMediaType
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.PreferenceItem
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MARK_DUPLICATE_CHAPTER_READ_EXISTING
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MARK_DUPLICATE_CHAPTER_READ_NEW
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MARK_DUPLICATE_EPISODE_SEEN_EXISTING
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MARK_DUPLICATE_EPISODE_SEEN_NEW
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.collectAsStateWithLifecycle
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** What Títulos and Explorar show, and what swiping a chapter or episode does. */
object SettingsContentScreen : SearchableSettings {

    @Composable
    @ReadOnlyComposable
    override fun getTitleRes() = AYMR.strings.settings_content

    @Composable
    override fun getPreferences(): List<Preference> {
        val libraryPreferences = remember { Injekt.get<LibraryPreferences>() }
        val uiPreferences = remember { Injekt.get<UiPreferences>() }

        return listOf(
            getDisplayGroup(uiPreferences, libraryPreferences),
            getOpeningGroup(uiPreferences),
            getChaptersAndEpisodesGroup(libraryPreferences),
        )
    }

    @Composable
    private fun getDisplayGroup(
        uiPreferences: UiPreferences,
        libraryPreferences: LibraryPreferences,
    ): Preference.PreferenceGroup {
        val fullNumberOfItemsPref = libraryPreferences.categoryFullNumberOfItems()
        val showFullNumberOfItems by fullNumberOfItemsPref.collectAsStateWithLifecycle()
        val showAnimeSectionPref = uiPreferences.showAnimeSection()
        val showMangaSectionPref = uiPreferences.showMangaSection()
        val showNovelSectionPref = uiPreferences.showNovelSection()
        val showAnimeSection by showAnimeSectionPref.collectAsState()
        val showMangaSection by showMangaSectionPref.collectAsState()
        val showNovelSection by showNovelSectionPref.collectAsState()

        val preferenceItems = buildList<Preference.PreferenceItem<out Any>> {
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = showAnimeSectionPref,
                    title = stringResource(AYMR.strings.pref_show_anime_section),
                    subtitle = if (!showMangaSection && !showNovelSection) {
                        stringResource(AYMR.strings.pref_show_section_required)
                    } else {
                        null
                    },
                    onValueChanged = { newValue ->
                        newValue || showMangaSection || showNovelSection
                    },
                ),
            )
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = showMangaSectionPref,
                    title = stringResource(AYMR.strings.pref_show_manga_section),
                    subtitle = if (!showAnimeSection && !showNovelSection) {
                        stringResource(AYMR.strings.pref_show_section_required)
                    } else {
                        null
                    },
                    onValueChanged = { newValue ->
                        newValue || showAnimeSection || showNovelSection
                    },
                ),
            )
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = showNovelSectionPref,
                    title = stringResource(AYMR.strings.pref_show_novel_section),
                    subtitle = if (!showAnimeSection && !showMangaSection) {
                        stringResource(AYMR.strings.pref_show_section_required)
                    } else {
                        null
                    },
                    onValueChanged = { newValue ->
                        newValue || showAnimeSection || showMangaSection
                    },
                ),
            )
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = uiPreferences.auroraLibraryImmersiveMode(),
                    title = stringResource(AYMR.strings.pref_aurora_library_immersive_mode),
                    subtitle = stringResource(AYMR.strings.pref_aurora_library_immersive_mode_summary),
                ),
            )
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = uiPreferences.auroraLibrarySwipeSwitchesCategories(),
                    title = stringResource(AYMR.strings.pref_aurora_library_swipe_switches_categories),
                    subtitle = stringResource(
                        AYMR.strings.pref_aurora_library_swipe_switches_categories_summary,
                    ),
                ),
            )
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = fullNumberOfItemsPref,
                    title = stringResource(AYMR.strings.action_display_full_number_of_items),
                    subtitle = stringResource(AYMR.strings.action_display_full_number_of_items_summary),
                ),
            )
            if (showFullNumberOfItems) {
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = libraryPreferences.categoryGroupedNumberOfItems(),
                        title = stringResource(AYMR.strings.action_display_grouped_number_of_items),
                        subtitle = stringResource(
                            AYMR.strings.action_display_grouped_number_of_items_summary,
                        ),
                    ),
                )
            }
        }
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_display),
            preferenceItems = preferenceItems.toImmutableList(),
        )
    }

    @Composable
    private fun getOpeningGroup(uiPreferences: UiPreferences): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_opening),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.libraryStartMediaType(),
                    entries = LibraryStartMediaType.entries
                        .associateWith { stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_library_start_media_type),
                ),
            ),
        )
    }

    @Composable
    private fun getChaptersAndEpisodesGroup(libraryPreferences: LibraryPreferences): Preference.PreferenceGroup {
        val novelLabel = stringResource(AYMR.strings.label_novel)
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_chapters_and_episodes),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = libraryPreferences.swipeEpisodeStartAction(),
                    entries = persistentMapOf(
                        LibraryPreferences.EpisodeSwipeAction.Disabled to
                            stringResource(MR.strings.disabled),
                        LibraryPreferences.EpisodeSwipeAction.ToggleBookmark to
                            stringResource(AYMR.strings.action_bookmark_episode),
                        LibraryPreferences.EpisodeSwipeAction.ToggleFillermark to
                            stringResource(AYMR.strings.action_fillermark_episode),
                        LibraryPreferences.EpisodeSwipeAction.ToggleSeen to
                            stringResource(AYMR.strings.action_mark_as_seen),
                        LibraryPreferences.EpisodeSwipeAction.Download to
                            stringResource(MR.strings.action_download),
                    ),
                    title = stringResource(AYMR.strings.pref_episode_swipe_start),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = libraryPreferences.swipeEpisodeEndAction(),
                    entries = persistentMapOf(
                        LibraryPreferences.EpisodeSwipeAction.Disabled to
                            stringResource(MR.strings.disabled),
                        LibraryPreferences.EpisodeSwipeAction.ToggleBookmark to
                            stringResource(AYMR.strings.action_bookmark_episode),
                        LibraryPreferences.EpisodeSwipeAction.ToggleFillermark to
                            stringResource(AYMR.strings.action_fillermark_episode),
                        LibraryPreferences.EpisodeSwipeAction.ToggleSeen to
                            stringResource(AYMR.strings.action_mark_as_seen),
                        LibraryPreferences.EpisodeSwipeAction.Download to
                            stringResource(MR.strings.action_download),
                    ),
                    title = stringResource(AYMR.strings.pref_episode_swipe_end),
                ),
                Preference.PreferenceItem.MultiSelectListPreference(
                    preference = libraryPreferences.markDuplicateSeenEpisodeAsSeen(),
                    entries = persistentMapOf(
                        MARK_DUPLICATE_EPISODE_SEEN_EXISTING to
                            stringResource(AYMR.strings.pref_mark_duplicate_seen_episode_seen_existing),
                        MARK_DUPLICATE_EPISODE_SEEN_NEW to
                            stringResource(AYMR.strings.pref_mark_duplicate_seen_episode_seen_new),
                    ),
                    title = stringResource(AYMR.strings.pref_mark_duplicate_seen_episode_seen),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = libraryPreferences.swipeChapterStartAction(),
                    entries = persistentMapOf(
                        LibraryPreferences.ChapterSwipeAction.Disabled to
                            stringResource(MR.strings.disabled),
                        LibraryPreferences.ChapterSwipeAction.ToggleBookmark to
                            stringResource(MR.strings.action_bookmark),
                        LibraryPreferences.ChapterSwipeAction.ToggleRead to
                            stringResource(MR.strings.action_mark_as_read),
                        LibraryPreferences.ChapterSwipeAction.Download to
                            stringResource(MR.strings.action_download),
                    ),
                    title = stringResource(MR.strings.pref_chapter_swipe_start),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = libraryPreferences.swipeChapterEndAction(),
                    entries = persistentMapOf(
                        LibraryPreferences.ChapterSwipeAction.Disabled to
                            stringResource(MR.strings.disabled),
                        LibraryPreferences.ChapterSwipeAction.ToggleBookmark to
                            stringResource(MR.strings.action_bookmark),
                        LibraryPreferences.ChapterSwipeAction.ToggleRead to
                            stringResource(MR.strings.action_mark_as_read),
                        LibraryPreferences.ChapterSwipeAction.Download to
                            stringResource(MR.strings.action_download),
                    ),
                    title = stringResource(MR.strings.pref_chapter_swipe_end),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = libraryPreferences.swipeNovelChapterStartAction(),
                    entries = persistentMapOf(
                        LibraryPreferences.NovelSwipeAction.Disabled to
                            stringResource(MR.strings.disabled),
                        LibraryPreferences.NovelSwipeAction.ToggleBookmark to
                            stringResource(MR.strings.action_bookmark),
                        LibraryPreferences.NovelSwipeAction.ToggleRead to
                            stringResource(MR.strings.action_mark_as_read),
                        LibraryPreferences.NovelSwipeAction.Download to
                            stringResource(MR.strings.action_download),
                    ),
                    title = "${stringResource(MR.strings.pref_chapter_swipe_start)} ($novelLabel)",
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = libraryPreferences.swipeNovelChapterEndAction(),
                    entries = persistentMapOf(
                        LibraryPreferences.NovelSwipeAction.Disabled to
                            stringResource(MR.strings.disabled),
                        LibraryPreferences.NovelSwipeAction.ToggleBookmark to
                            stringResource(MR.strings.action_bookmark),
                        LibraryPreferences.NovelSwipeAction.ToggleRead to
                            stringResource(MR.strings.action_mark_as_read),
                        LibraryPreferences.NovelSwipeAction.Download to
                            stringResource(MR.strings.action_download),
                    ),
                    title = "${stringResource(MR.strings.pref_chapter_swipe_end)} ($novelLabel)",
                ),
                Preference.PreferenceItem.MultiSelectListPreference(
                    preference = libraryPreferences.markDuplicateReadChapterAsRead(),
                    entries = persistentMapOf(
                        MARK_DUPLICATE_CHAPTER_READ_EXISTING to
                            stringResource(MR.strings.pref_mark_duplicate_read_chapter_read_existing),
                        MARK_DUPLICATE_CHAPTER_READ_NEW to
                            stringResource(MR.strings.pref_mark_duplicate_read_chapter_read_new),
                    ),
                    title = stringResource(MR.strings.pref_mark_duplicate_read_chapter_read),
                ),
            ),
        )
    }
}
