package eu.kanade.presentation.more.settings.screen.player

import eu.kanade.presentation.more.settings.screen.TabbedSettings
import tachiyomi.i18n.aniyomi.AYMR

object SettingsVideoScreen : TabbedSettings {

    override val titleRes get() = AYMR.strings.label_video_reading

    override fun tabs() = listOf(
        PlayerPlaybackTab,
        PlayerGesturesTab,
        PlayerSubtitlesAndAudioTab,
        PlayerAppearanceTab,
        PlayerAdvancedTab,
    )
}
