package eu.kanade.presentation.more.settings.screen.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.screen.SettingsTab
import eu.kanade.tachiyomi.ui.player.LongPressGesture
import eu.kanade.tachiyomi.ui.player.SingleActionGesture
import eu.kanade.tachiyomi.ui.player.settings.GesturePreferences
import eu.kanade.tachiyomi.ui.player.settings.PlayerPreferences
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toPersistentMap
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
internal object PlayerGesturesTab : SettingsTab {

    override val titleRes get() = AYMR.strings.pref_player_gestures

    @Composable
    override fun getPreferences(): List<Preference> {
        val gesturePreferences = remember { Injekt.get<GesturePreferences>() }

        return listOf(
            getSlidersGroup(gesturePreferences = gesturePreferences),
            getSeekingGroup(gesturePreferences = gesturePreferences),
            getDoubleTapGroup(gesturePreferences = gesturePreferences),
            getLongPressGroup(gesturePreferences = gesturePreferences),
            getMediaControlsGroup(gesturePreferences = gesturePreferences),
        )
    }

    @Composable
    private fun getSlidersGroup(gesturePreferences: GesturePreferences): Preference.PreferenceGroup {
        val enableVolumeBrightnessGestures = gesturePreferences.gestureVolumeBrightness()
        val playerPreferences = remember { Injekt.get<PlayerPreferences>() }
        val swapVol = gesturePreferences.swapVolumeBrightness()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_player_sliders),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = enableVolumeBrightnessGestures,
                    title = stringResource(AYMR.strings.enable_volume_brightness_gestures),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = swapVol,
                    title = stringResource(AYMR.strings.pref_controls_swap_vol_brightness),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = playerPreferences.allowGestures(),
                    title = stringResource(AYMR.strings.pref_controls_allow_gestures_in_panels),
                ),
            ),
        )
    }

    @Composable
    private fun getSeekingGroup(gesturePreferences: GesturePreferences): Preference.PreferenceGroup {
        val enableHorizontalSeekGesture = gesturePreferences.gestureHorizontalSeek()
        val showSeekbar = gesturePreferences.showSeekBar()
        val skipLengthPreference = gesturePreferences.skipLengthPreference()
        val playerSmoothSeek = gesturePreferences.playerSmoothSeek()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_player_seeking),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = enableHorizontalSeekGesture,
                    title = stringResource(AYMR.strings.enable_horizontal_seek_gesture),
                    subtitle = stringResource(AYMR.strings.enable_horizontal_seek_gesture_summary),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = showSeekbar,
                    title = stringResource(AYMR.strings.pref_show_seekbar),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = skipLengthPreference,
                    entries = persistentMapOf(
                        30 to stringResource(AYMR.strings.pref_skip_30),
                        20 to stringResource(AYMR.strings.pref_skip_20),
                        10 to stringResource(AYMR.strings.pref_skip_10),
                        5 to stringResource(AYMR.strings.pref_skip_5),
                        3 to stringResource(AYMR.strings.pref_skip_3),
                        0 to stringResource(AYMR.strings.pref_skip_disable),
                    ),
                    title = stringResource(AYMR.strings.pref_skip_length),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = playerSmoothSeek,
                    title = stringResource(AYMR.strings.pref_player_smooth_seek),
                    subtitle = stringResource(AYMR.strings.pref_player_smooth_seek_summary),
                ),
            ),
        )
    }

    @Composable
    private fun getDoubleTapGroup(gesturePreferences: GesturePreferences): Preference.PreferenceGroup {
        val leftDoubleTap = gesturePreferences.leftDoubleTapGesture()
        val centerDoubleTap = gesturePreferences.centerDoubleTapGesture()
        val rightDoubleTap = gesturePreferences.rightDoubleTapGesture()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_double_tap),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = leftDoubleTap,
                    entries = listOf(
                        SingleActionGesture.None,
                        SingleActionGesture.Seek,
                        SingleActionGesture.PlayPause,
                        SingleActionGesture.Switch,
                        SingleActionGesture.Custom,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_left_double_tap),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = centerDoubleTap,
                    entries = listOf(
                        SingleActionGesture.None,
                        SingleActionGesture.PlayPause,
                        SingleActionGesture.Custom,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_center_double_tap),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = rightDoubleTap,
                    entries = listOf(
                        SingleActionGesture.None,
                        SingleActionGesture.Seek,
                        SingleActionGesture.PlayPause,
                        SingleActionGesture.Switch,
                        SingleActionGesture.Custom,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_right_double_tap),
                ),
                Preference.PreferenceItem.InfoPreference(
                    title = stringResource(AYMR.strings.pref_double_tap_info),
                ),
            ),
        )
    }

    @Composable
    private fun getMediaControlsGroup(gesturePreferences: GesturePreferences): Preference.PreferenceGroup {
        val mediaPrevious = gesturePreferences.mediaPreviousGesture()
        val mediaPlayPause = gesturePreferences.mediaPlayPauseGesture()
        val mediaNext = gesturePreferences.mediaNextGesture()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_media_controls),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = mediaPrevious,
                    entries = listOf(
                        SingleActionGesture.None,
                        SingleActionGesture.Seek,
                        SingleActionGesture.PlayPause,
                        SingleActionGesture.Switch,
                        SingleActionGesture.Custom,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_media_previous),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = mediaPlayPause,
                    entries = listOf(
                        SingleActionGesture.None,
                        SingleActionGesture.PlayPause,
                        SingleActionGesture.Custom,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_media_playpause),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = mediaNext,
                    entries = listOf(
                        SingleActionGesture.None,
                        SingleActionGesture.Seek,
                        SingleActionGesture.PlayPause,
                        SingleActionGesture.Switch,
                        SingleActionGesture.Custom,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_media_next),
                ),
                Preference.PreferenceItem.InfoPreference(
                    title = stringResource(AYMR.strings.pref_media_info),
                ),
            ),
        )
    }

    @Composable
    private fun getLongPressGroup(gesturePreferences: GesturePreferences): Preference.PreferenceGroup {
        val longPress = gesturePreferences.longPressGesture()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_long_press),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = longPress,
                    entries = listOf(
                        LongPressGesture.None,
                        LongPressGesture.Screenshot,
                        LongPressGesture.PlaybackSpeed,
                    ).associateWith { stringResource(it.stringRes) }.toPersistentMap(),
                    title = stringResource(AYMR.strings.pref_long_press_action),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = gesturePreferences.speedGestureResetOnRelease(),
                    title = stringResource(AYMR.strings.player_speed_gesture_reset_on_release),
                    subtitle = stringResource(AYMR.strings.player_speed_gesture_reset_on_release_summary),
                ),
            ),
        )
    }
}
