package eu.kanade.tachiyomi.ui.more

import androidx.compose.animation.graphics.ExperimentalAnimationGraphicsApi
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabOptions
import dev.h80r.mugen.BuildConfig
import dev.h80r.mugen.R
import eu.kanade.domain.base.BasePreferences
import eu.kanade.presentation.more.MoreEntry
import eu.kanade.presentation.more.MoreScreenAurora
import eu.kanade.presentation.more.resolveMoreLayout
import eu.kanade.presentation.more.settings.screen.SettingsSearchScreen
import eu.kanade.presentation.util.Tab
import eu.kanade.presentation.util.rememberNavBarLayout
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.home.HomeHubScreen
import eu.kanade.tachiyomi.ui.library.novel.quotes.NovelQuotesLibraryScreen
import eu.kanade.tachiyomi.ui.setting.SettingsScreen
import eu.kanade.tachiyomi.ui.stats.StatsTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

data object MoreTab : Tab {

    @OptIn(ExperimentalAnimationGraphicsApi::class)
    override val options: TabOptions
        @Composable
        get() {
            val isSelected = LocalTabNavigator.current.current.key == key
            val image = AnimatedImageVector.animatedVectorResource(R.drawable.anim_more_enter)
            return TabOptions(
                index = 4u,
                title = stringResource(MR.strings.label_more),
                icon = rememberAnimatedVectorPainter(image, isSelected),
            )
        }

    override suspend fun onReselect(navigator: Navigator) {
        navigator.push(SettingsScreen())
    }

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { MoreScreenModel() }
        val navBarLayout = rememberNavBarLayout()

        val downloadedOnly by screenModel.downloadedOnlyFlow.collectAsStateWithLifecycle()
        val incognitoMode by screenModel.incognitoModeFlow.collectAsStateWithLifecycle()

        MoreScreenAurora(
            layout = remember(navBarLayout) { resolveMoreLayout(navBarLayout, BuildConfig.DEBUG) },
            downloadedOnly = downloadedOnly,
            incognitoMode = incognitoMode,
            onSearchClick = { navigator.push(SettingsSearchScreen()) },
            onEntryClick = { entry ->
                when (entry) {
                    MoreEntry.DownloadedOnly -> screenModel.toggleDownloadedOnly()
                    MoreEntry.Incognito -> screenModel.toggleIncognitoMode()
                    else -> entry.route()?.let(navigator::push)
                }
            },
        )
    }
}

/** The screen [this] opens, or null for the modes, which are switched in place. */
internal fun MoreEntry.route(): Screen? = when (this) {
    MoreEntry.History -> HistoriesTab
    MoreEntry.Updates -> UpdatesTab
    MoreEntry.Stats -> StatsTab
    MoreEntry.Quotes -> NovelQuotesLibraryScreen()
    MoreEntry.Explore -> HomeHubScreen
    MoreEntry.Sources -> BrowseTab
    MoreEntry.DownloadedOnly, MoreEntry.Incognito -> null
    MoreEntry.Settings -> SettingsScreen()
    MoreEntry.DebugAppUpdatePreview -> DebugAppUpdatePreviewScreen()
    MoreEntry.DebugUpdatedChangelogPreview -> DebugUpdatedChangelogPreviewScreen()
}

class MoreScreenModel(
    private val preferences: BasePreferences = Injekt.get(),
) : ScreenModel {

    val downloadedOnlyFlow: StateFlow<Boolean> = preferences.downloadedOnly().changes()
        .stateIn(screenModelScope, SharingStarted.Eagerly, preferences.downloadedOnly().get())

    val incognitoModeFlow: StateFlow<Boolean> = preferences.incognitoMode().changes()
        .stateIn(screenModelScope, SharingStarted.Eagerly, preferences.incognitoMode().get())

    fun getDownloadedOnly(): Boolean = preferences.downloadedOnly().get()
    fun getIncognitoMode(): Boolean = preferences.incognitoMode().get()

    fun toggleDownloadedOnly() {
        preferences.downloadedOnly().set(!getDownloadedOnly())
    }

    fun toggleIncognitoMode() {
        preferences.incognitoMode().set(!getIncognitoMode())
    }
}
