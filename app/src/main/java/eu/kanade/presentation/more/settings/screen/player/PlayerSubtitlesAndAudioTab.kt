package eu.kanade.presentation.more.settings.screen.player

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.screen.SettingsTab
import eu.kanade.presentation.player.components.SubtitleStylePreviewAndPresets
import eu.kanade.tachiyomi.ui.player.controls.components.panels.SubtitlesBorderStyle
import eu.kanade.tachiyomi.ui.player.settings.AudioChannels
import eu.kanade.tachiyomi.ui.player.settings.AudioPreferences
import eu.kanade.tachiyomi.ui.player.settings.SubtitlePreferences
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableMap
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.util.Locale
import java.util.MissingResourceException

internal object PlayerSubtitlesAndAudioTab : SettingsTab {

    override val titleRes get() = AYMR.strings.settings_tab_subtitles_and_audio

    @Composable
    override fun getPreferences(): List<Preference> {
        val subtitlePreferences = remember { Injekt.get<SubtitlePreferences>() }

        val langPref = subtitlePreferences.preferredSubLanguages()
        val exactMatchPref = subtitlePreferences.preferExactSubtitleMatch()
        val whitelist = subtitlePreferences.subtitleWhitelist()
        val blacklist = subtitlePreferences.subtitleBlacklist()

        val fontSizePref = subtitlePreferences.subtitleFontSize()
        val fontSize by fontSizePref.collectAsState()
        val boldPref = subtitlePreferences.boldSubtitles()
        val italicPref = subtitlePreferences.italicSubtitles()
        val borderStylePref = subtitlePreferences.borderStyleSubtitles()
        val subtitlePosPref = subtitlePreferences.subtitlePos()
        val subtitlePos by subtitlePosPref.collectAsState()
        val overrideAssPref = subtitlePreferences.overrideSubsASS()

        return listOf(
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.player_subtitle_group_appearance),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.CustomPreference(
                        title = stringResource(AYMR.strings.player_subtitle_group_appearance),
                        content = {
                            SubtitleStylePreviewAndPresets(
                                subtitlePreferences = subtitlePreferences,
                                applyLiveToMpv = false,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        },
                    ),
                    Preference.PreferenceItem.SliderPreference(
                        value = fontSize.coerceIn(24, 96),
                        valueRange = 24..96,
                        title = stringResource(AYMR.strings.player_sheets_sub_typography_font_size),
                        subtitle = fontSize.toString(),
                        onValueChanged = {
                            fontSizePref.set(it)
                            true
                        },
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = borderStylePref,
                        entries = SubtitlesBorderStyle.entries.associateWith {
                            stringResource(it.titleRes)
                        }.toImmutableMap(),
                        title = stringResource(AYMR.strings.player_sheets_sub_typography_border_style),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = boldPref,
                        title = stringResource(AYMR.strings.player_subtitle_bold),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = italicPref,
                        title = stringResource(AYMR.strings.player_subtitle_italic),
                    ),
                    Preference.PreferenceItem.SliderPreference(
                        value = subtitlePos.coerceIn(0, 150),
                        valueRange = 0..150,
                        title = stringResource(AYMR.strings.player_sheets_sub_position),
                        subtitle = subtitlePos.toString(),
                        onValueChanged = {
                            subtitlePosPref.set(it)
                            true
                        },
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = overrideAssPref,
                        title = stringResource(AYMR.strings.player_sheets_sub_override_ass),
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.player_subtitle_group_tracks),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.EditTextInfoPreference(
                        preference = langPref,
                        dialogSubtitle = stringResource(AYMR.strings.pref_player_subtitle_lang_info),
                        title = stringResource(AYMR.strings.pref_player_subtitle_lang),
                        validate = { invalidLanguage(it) == null },
                        errorMessage = { value ->
                            invalidLanguage(value)
                                ?.let { stringResource(AYMR.strings.pref_player_subtitle_invalid_lang, it) }
                                .orEmpty()
                        },
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = exactMatchPref,
                        title = stringResource(AYMR.strings.pref_player_subtitle_exact_match),
                        subtitle = stringResource(AYMR.strings.pref_player_subtitle_exact_match_summary),
                    ),
                    Preference.PreferenceItem.EditTextInfoPreference(
                        preference = whitelist,
                        dialogSubtitle = stringResource(AYMR.strings.pref_player_subtitle_whitelist_info),
                        title = stringResource(AYMR.strings.pref_player_subtitle_whitelist),
                    ),
                    Preference.PreferenceItem.EditTextInfoPreference(
                        preference = blacklist,
                        dialogSubtitle = stringResource(AYMR.strings.pref_player_subtitle_blacklist_info),
                        title = stringResource(AYMR.strings.pref_player_subtitle_blacklist),
                    ),
                ),
            ),
            getAudioGroup(),
        )
    }

    @Composable
    private fun getAudioGroup(): Preference.PreferenceGroup {
        val audioPreferences = remember { Injekt.get<AudioPreferences>() }

        val prefLangs = audioPreferences.preferredAudioLanguages()
        val pitchCorrection = audioPreferences.enablePitchCorrection()
        val audioNormalization = audioPreferences.audioNormalization()
        val audioChannels = audioPreferences.audioChannels()
        val boostCapPref = audioPreferences.volumeBoostCap()
        val boostCap by boostCapPref.collectAsState()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_player_audio),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.EditTextInfoPreference(
                    preference = prefLangs,
                    dialogSubtitle = stringResource(AYMR.strings.pref_player_audio_lang_info),
                    title = stringResource(AYMR.strings.pref_player_audio_lang),
                    validate = { invalidLanguage(it) == null },
                    errorMessage = { value ->
                        invalidLanguage(value)
                            ?.let { stringResource(AYMR.strings.pref_player_subtitle_invalid_lang, it) }
                            .orEmpty()
                    },
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = pitchCorrection,
                    title = stringResource(AYMR.strings.pref_player_audio_pitch_correction),
                    subtitle = stringResource(AYMR.strings.pref_player_audio_pitch_correction_summary),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = audioNormalization,
                    title = stringResource(AYMR.strings.pref_player_audio_normalization),
                    subtitle = stringResource(AYMR.strings.pref_player_audio_normalization_summary),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = audioChannels,
                    entries = AudioChannels.entries.associateWith {
                        stringResource(it.titleRes)
                    }.toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_player_audio_channels),
                ),
                Preference.PreferenceItem.SliderPreference(
                    value = boostCap,
                    valueRange = 0..200,
                    title = stringResource(AYMR.strings.pref_player_audio_boost_cap),
                    subtitle = boostCap.toString(),
                    onValueChanged = {
                        boostCapPref.set(it)
                        true
                    },
                ),
            ),
        )
    }

    /** The first language in a comma-separated list that does not exist, or null when all do. */
    private fun invalidLanguage(languages: String): String? {
        return languages.split(",").filter(String::isNotEmpty).map(String::trim).find {
            try {
                val locale = Locale.forLanguageTag(it)
                locale.isO3Language == locale.language && locale.language == locale.getDisplayName(Locale.ENGLISH)
            } catch (_: MissingResourceException) {
                true
            }
        }
    }
}
