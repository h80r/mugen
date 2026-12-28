package eu.kanade.tachiyomi.ui.setting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.more.settings.LocalSettingsPaneContext
import eu.kanade.presentation.more.settings.SettingsPaneContext
import eu.kanade.presentation.more.settings.screen.SettingsBackupScreen
import eu.kanade.presentation.more.settings.screen.SettingsMainScreen
import eu.kanade.presentation.more.settings.screen.SettingsThemeScreen
import eu.kanade.presentation.more.settings.screen.SettingsTrackingScreen
import eu.kanade.presentation.more.settings.screen.about.AboutScreen
import eu.kanade.presentation.util.DefaultNavigatorScreenTransition
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import eu.kanade.presentation.util.isTabletUi
import tachiyomi.presentation.core.components.TwoPanelBox

class SettingsScreen(
    private val destination: Int? = null,
) : Screen() {

    constructor(destination: Destination) : this(destination.id)

    @Composable
    override fun Content() {
        val parentNavigator = LocalNavigator.currentOrThrow
        if (!useTwoSettingsPanes(isTabletUi(), LocalConfiguration.current.screenWidthDp)) {
            Navigator(
                screen = when (destination) {
                    Destination.About.id -> AboutScreen
                    Destination.Backup.id -> SettingsBackupScreen
                    Destination.Tracking.id -> SettingsTrackingScreen
                    else -> SettingsMainScreen
                },
                content = {
                    val pop: () -> Unit = {
                        if (it.canPop) {
                            it.pop()
                        } else {
                            parentNavigator.pop()
                        }
                    }
                    CompositionLocalProvider(
                        LocalBackPress provides pop,
                        LocalSettingsPaneContext provides SettingsPaneContext.SinglePane,
                    ) {
                        DefaultNavigatorScreenTransition(navigator = it)
                    }
                },
            )
        } else {
            Navigator(
                screen = when (destination) {
                    Destination.About.id -> AboutScreen
                    Destination.Backup.id -> SettingsBackupScreen
                    Destination.Tracking.id -> SettingsTrackingScreen
                    else -> SettingsThemeScreen
                },
            ) {
                val insets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
                // Each pane only has to keep clear of the camera on its own side of the screen
                val cutout = WindowInsets.displayCutout
                TwoPanelBox(
                    modifier = Modifier
                        .windowInsetsPadding(insets)
                        .consumeWindowInsets(insets),
                    startContent = {
                        CompositionLocalProvider(
                            LocalBackPress provides parentNavigator::pop,
                            LocalSettingsPaneContext provides SettingsPaneContext.TwoPanePrimary,
                        ) {
                            Box(modifier = Modifier.consumeWindowInsets(cutout.only(WindowInsetsSides.End))) {
                                SettingsMainScreen.Content(twoPane = true)
                            }
                        }
                    },
                    endContent = {
                        CompositionLocalProvider(
                            LocalSettingsPaneContext provides SettingsPaneContext.TwoPaneSecondary,
                        ) {
                            Box(modifier = Modifier.consumeWindowInsets(cutout.only(WindowInsetsSides.Start))) {
                                DefaultNavigatorScreenTransition(navigator = it)
                            }
                        }
                    },
                )
            }
        }
    }

    sealed class Destination(val id: Int) {
        data object About : Destination(0)
        data object Backup : Destination(1)
        data object Tracking : Destination(2)
    }
}

private const val TWO_PANES_MIN_WIDTH_DP = 600

/** The tablet interface can be forced on a phone, where two panes would leave no room for the text. */
internal fun useTwoSettingsPanes(isTabletUi: Boolean, windowWidthDp: Int): Boolean =
    isTabletUi && windowWidthDp >= TWO_PANES_MIN_WIDTH_DP
