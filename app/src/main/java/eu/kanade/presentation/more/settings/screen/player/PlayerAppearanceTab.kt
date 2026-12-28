package eu.kanade.presentation.more.settings.screen.player

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.screen.SettingsTab
import eu.kanade.presentation.more.settings.screen.player.custombutton.PlayerSettingsCustomButtonScreen
import eu.kanade.presentation.more.settings.screen.player.layout.PlayerSettingsLayoutScreen
import eu.kanade.tachiyomi.ui.player.layout.PlayerLayoutOrientation
import eu.kanade.tachiyomi.ui.player.settings.PlayerPreferences
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentMap
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.text.NumberFormat

/** How the player looks, including where each control goes. */
internal object PlayerAppearanceTab : SettingsTab {

    override val titleRes get() = MR.strings.pref_category_appearance

    @Composable
    override fun getPreferences(): List<Preference> {
        val playerPreferences = remember { Injekt.get<PlayerPreferences>() }

        return listOf(
            getDisplayGroup(playerPreferences = playerPreferences),
            getChromeGroup(playerPreferences = playerPreferences),
            getLayoutGroup(),
        )
    }

    @Composable
    private fun getDisplayGroup(playerPreferences: PlayerPreferences): Preference.PreferenceGroup {
        val fullScreen = playerPreferences.playerFullscreen()
        val hideControls = playerPreferences.hideControls()
        val displayVol = playerPreferences.displayVolPer()
        val showSystemBar = playerPreferences.showSystemStatusBar()
        val reduceMotion = playerPreferences.reduceMotion()
        val hideTime = playerPreferences.playerTimeToDisappear()

        val panelOpacityPref = playerPreferences.panelOpacity()
        val panelOpacity by panelOpacityPref.collectAsState()
        val numberFormat = remember { NumberFormat.getPercentInstance() }

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_category_display),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = playerPreferences.showLoadingCircle(),
                    title = stringResource(AYMR.strings.pref_controls_show_loading),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = playerPreferences.showCurrentChapter(),
                    title = stringResource(AYMR.strings.pref_controls_show_chapter_indicator),
                    subtitle = stringResource(AYMR.strings.pref_controls_show_chapter_indicator_info),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = fullScreen,
                    title = stringResource(AYMR.strings.pref_player_fullscreen),
                    enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P,
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = hideControls,
                    title = stringResource(AYMR.strings.pref_player_hide_controls),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = displayVol,
                    title = stringResource(AYMR.strings.pref_controls_display_volume_percentage),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = showSystemBar,
                    title = stringResource(AYMR.strings.pref_show_system_bar),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = reduceMotion,
                    title = stringResource(AYMR.strings.pref_reduce_motion),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = hideTime,
                    entries = listOf(500, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500, 5000).associateWith {
                        stringResource(AYMR.strings.pref_player_time_to_disappear_summary, it)
                    }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_player_time_to_disappear),
                ),
                Preference.PreferenceItem.SliderPreference(
                    value = panelOpacity,
                    valueRange = 0..100,
                    title = stringResource(AYMR.strings.pref_panel_opacity),
                    subtitle = numberFormat.format(panelOpacity / 100f),
                    onValueChanged = {
                        panelOpacityPref.set(it)
                        true
                    },
                ),
            ),
        )
    }

    @Composable
    private fun getChromeGroup(playerPreferences: PlayerPreferences): Preference.PreferenceGroup {
        val navigator = LocalNavigator.currentOrThrow
        val showCustomButtons = playerPreferences.showCustomButtons()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_player_chrome),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = showCustomButtons,
                    title = stringResource(AYMR.strings.pref_show_custom_buttons),
                    subtitle = stringResource(AYMR.strings.pref_show_custom_buttons_summary),
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_player_custom_button),
                    subtitle = stringResource(AYMR.strings.pref_player_custom_button_summary),
                    onClick = { navigator.push(PlayerSettingsCustomButtonScreen) },
                ),
            ),
        )
    }

    @Composable
    private fun getLayoutGroup(): Preference.PreferenceGroup {
        val navigator = LocalNavigator.currentOrThrow

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_player_layout),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_player_layout_portrait),
                    subtitle = stringResource(AYMR.strings.pref_player_layout_portrait_summary),
                    onClick = {
                        navigator.push(PlayerSettingsLayoutScreen(PlayerLayoutOrientation.Portrait))
                    },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_player_layout_landscape),
                    subtitle = stringResource(AYMR.strings.pref_player_layout_landscape_summary),
                    onClick = {
                        navigator.push(PlayerSettingsLayoutScreen(PlayerLayoutOrientation.Landscape))
                    },
                ),
            ),
        )
    }
}
