package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.components.TabContent
import eu.kanade.presentation.components.TabbedScreenAurora
import eu.kanade.presentation.more.settings.LocalSettingsUiStyle
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.PreferenceScreen
import eu.kanade.presentation.more.settings.rememberResolvedSettingsUiStyle
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import kotlinx.collections.immutable.toImmutableList
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

/** A Settings screen split in tabs. Implementations are objects, like those of [SearchableSettings]. */
interface TabbedSettings : VoyagerScreen {

    val titleRes: StringResource

    fun tabs(): List<SettingsTab>

    /** Screen models to keep while [this] route is open, whichever tab it starts on. */
    @Composable
    fun VoyagerScreen.RememberSession() = Unit

    @Composable
    override fun Content() = TabbedSettingsContent(this, initialTab = 0)
}

interface SettingsTab {

    val titleRes: StringResource

    @Composable
    fun getPreferences(): List<Preference>
}

internal fun SettingsTab(titleRes: StringResource, preferences: @Composable () -> List<Preference>): SettingsTab {
    return object : SettingsTab {
        override val titleRes = titleRes

        @Composable
        override fun getPreferences() = preferences()
    }
}

/** A route that lands inside [whole], which is the screen listed on a card. */
internal interface SettingsPartScreen : VoyagerScreen {
    val whole: VoyagerScreen
}

/** Opens [settings] on one of its tabs, so that a search result lands on the right one. */
internal data class SettingsTabScreen(
    val settings: TabbedSettings,
    val tab: Int,
) : Screen(), SettingsPartScreen {

    override val whole get() = settings

    @Composable
    override fun Content() = TabbedSettingsContent(settings, initialTab = tab)
}

@Composable
private fun VoyagerScreen.TabbedSettingsContent(settings: TabbedSettings, initialTab: Int) {
    with(settings) { RememberSession() }
    val handleBack = LocalBackPress.current
    val navigator = LocalNavigator.currentOrThrow
    val navigateUp = resolveSearchableSettingsBackPress(
        handleBack = handleBack,
        navigatorPop = { navigator.pop() },
    )
    val tabs = settings.tabs().map { it.toTabContent(navigateUp) }.toImmutableList()

    TabbedScreenAurora(
        titleRes = settings.titleRes,
        tabs = tabs,
        state = rememberPagerState(initialPage = initialTab) { tabs.size },
        scrollable = true,
    )
}

internal fun SettingsTab.toTabContent(navigateUp: (() -> Unit)?) = TabContent(
    titleRes = titleRes,
    content = { contentPadding, _ ->
        CompositionLocalProvider(LocalSettingsUiStyle provides rememberResolvedSettingsUiStyle()) {
            PreferenceScreen(items = getPreferences(), contentPadding = contentPadding)
        }
    },
    navigateUp = navigateUp,
)
