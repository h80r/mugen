package eu.kanade.presentation.more.settings.screen.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import aniyomi.core.common.torrent.ProxyMode
import aniyomi.core.common.torrent.TorrentPreferences
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.components.AuroraFrostCancel
import eu.kanade.presentation.components.AuroraFrostConfirm
import eu.kanade.presentation.components.AuroraFrostDialog
import eu.kanade.presentation.more.settings.LocalSettingsUiStyle
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.SettingsUiStyle
import eu.kanade.presentation.more.settings.screen.SettingsTab
import eu.kanade.presentation.more.settings.screen.player.editor.PlayerSettingsEditorScreen
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.tachiyomi.data.torrent.service.TorrentServerService
import eu.kanade.tachiyomi.ui.player.Anime4KShaderPreset
import eu.kanade.tachiyomi.ui.player.Debanding
import eu.kanade.tachiyomi.ui.player.DecoderPreset
import eu.kanade.tachiyomi.ui.player.DecoderPresetSnapshot
import eu.kanade.tachiyomi.ui.player.HdrToneMappingMode
import eu.kanade.tachiyomi.ui.player.MotionInterpolationMode
import eu.kanade.tachiyomi.ui.player.settings.AdvancedPlayerPreferences
import eu.kanade.tachiyomi.ui.player.settings.DecoderPreferences
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableMap
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** mpv files and scripts, decoding and torrents. */
internal object PlayerAdvancedTab : SettingsTab {

    override val titleRes get() = AYMR.strings.pref_player_advanced

    @Composable
    override fun getPreferences(): List<Preference> = getMpvItems() + getDecoderGroups() + getTorrentsGroup()

    @Composable
    private fun getMpvItems(): List<Preference> {
        val navigator = LocalNavigator.currentOrThrow
        val advancedPlayerPreferences = remember { Injekt.get<AdvancedPlayerPreferences>() }
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        val enableUserFiles = advancedPlayerPreferences.mpvUserFiles()
        val mpvConf = advancedPlayerPreferences.mpvConf()
        val mpvInput = advancedPlayerPreferences.mpvInput()

        return listOf(
            Preference.PreferenceItem.SwitchPreference(
                preference = enableUserFiles,
                title = stringResource(AYMR.strings.pref_mpv_user_files),
                subtitle = stringResource(AYMR.strings.pref_mpv_user_files_summary),
            ),
            Preference.PreferenceItem.MPVConfPreference(
                preference = mpvConf,
                scope = scope,
                context = context,
                fileName = "mpv.conf",
                title = stringResource(AYMR.strings.pref_mpv_conf),
            ),
            Preference.PreferenceItem.MPVConfPreference(
                preference = mpvInput,
                scope = scope,
                context = context,
                fileName = "input.conf",
                title = stringResource(AYMR.strings.pref_mpv_input),
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(AYMR.strings.pref_player_editor),
                subtitle = stringResource(AYMR.strings.pref_player_editor_summary),
                onClick = { navigator.push(PlayerSettingsEditorScreen) },
            ),
        )
    }

    @Composable
    private fun getDecoderGroups(): List<Preference> {
        val decoderPreferences = remember { Injekt.get<DecoderPreferences>() }

        val decoderPresetPref = decoderPreferences.decoderPreset()
        val tryHw = decoderPreferences.tryHWDecoding()
        val useGpuNext = decoderPreferences.gpuNext()
        val debanding = decoderPreferences.videoDebanding()
        val anime4k = decoderPreferences.anime4kShaderPreset()
        val motionInterpolation = decoderPreferences.motionInterpolationMode()
        val hdrToneMapping = decoderPreferences.hdrToneMappingMode()
        val matchRefreshRate = decoderPreferences.matchDisplayRefreshRate()
        val yuv420p = decoderPreferences.useYUV420P()

        val selectedPreset by decoderPresetPref.collectAsState()
        val tryHwValue by tryHw.collectAsState()
        val gpuNextValue by useGpuNext.collectAsState()
        val debandingValue by debanding.collectAsState()
        val anime4kValue by anime4k.collectAsState()
        val motionValue by motionInterpolation.collectAsState()
        val yuv420pValue by yuv420p.collectAsState()

        val currentSnapshot = remember(
            tryHwValue,
            gpuNextValue,
            debandingValue,
            anime4kValue,
            motionValue,
            yuv420pValue,
        ) {
            DecoderPresetSnapshot(
                tryHwDecoding = tryHwValue,
                gpuNext = gpuNextValue,
                videoDebanding = debandingValue,
                anime4kShaderPreset = anime4kValue,
                motionInterpolationMode = motionValue,
                useYuv420p = yuv420pValue,
            )
        }
        val activePreset = remember(selectedPreset, currentSnapshot) {
            DecoderPreset.resolveActive(selectedPreset, currentSnapshot)
        }
        val featureTags = remember(currentSnapshot) {
            DecoderPreset.describeFeatureTags(currentSnapshot)
        }

        return listOf(
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.pref_decoder_preset_title),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.CustomPreference(
                        title = stringResource(AYMR.strings.pref_decoder_preset_title),
                        content = {
                            DecoderPresetOverviewCard(
                                activePreset = activePreset,
                                featureTags = featureTags,
                                onSelectPreset = { preset ->
                                    decoderPresetPref.set(preset)
                                    preset.applyTo(decoderPreferences)
                                },
                            )
                        },
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.player_decoder_group_core),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = tryHw,
                        title = stringResource(AYMR.strings.pref_try_hw),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = useGpuNext,
                        title = stringResource(AYMR.strings.pref_gpu_next_title),
                        subtitle = stringResource(AYMR.strings.pref_gpu_next_subtitle),
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = debanding,
                        entries = Debanding.entries.associateWith { stringResource(it.titleRes) }
                            .toImmutableMap(),
                        title = stringResource(AYMR.strings.pref_debanding_title),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = yuv420p,
                        title = stringResource(AYMR.strings.pref_use_yuv420p_title),
                        subtitle = stringResource(AYMR.strings.pref_use_yuv420p_subtitle),
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.player_decoder_group_enhancement),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.ListPreference(
                        preference = anime4k,
                        entries = Anime4KShaderPreset.entries.associateWith { stringResource(it.titleRes) }
                            .toImmutableMap(),
                        title = stringResource(AYMR.strings.pref_anime4k_title),
                        subtitle = stringResource(AYMR.strings.pref_anime4k_subtitle),
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = motionInterpolation,
                        entries = MotionInterpolationMode.entries.associateWith {
                            stringResource(it.titleRes)
                        }.toImmutableMap(),
                        title = stringResource(AYMR.strings.pref_motion_interpolation_title),
                        subtitle = stringResource(AYMR.strings.pref_motion_interpolation_subtitle),
                    ),
                    Preference.PreferenceItem.ListPreference(
                        preference = hdrToneMapping,
                        entries = HdrToneMappingMode.entries.associateWith {
                            stringResource(it.titleRes)
                        }.toImmutableMap(),
                        title = stringResource(AYMR.strings.pref_hdr_tone_mapping_title),
                        subtitle = stringResource(AYMR.strings.pref_hdr_tone_mapping_subtitle),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = matchRefreshRate,
                        title = stringResource(AYMR.strings.pref_match_display_refresh_rate_title),
                        subtitle = stringResource(AYMR.strings.pref_match_display_refresh_rate_subtitle),
                    ),
                ),
            ),
        )
    }

    @Composable
    private fun getTorrentsGroup(): Preference.PreferenceGroup {
        val torrentPreferences = remember { Injekt.get<TorrentPreferences>() }
        var showNotice by remember { mutableStateOf(false) }

        if (showNotice) {
            val dialogContent: @Composable () -> Unit = {
                Text(
                    stringResource(AYMR.strings.pref_player_torrents_notice_text) +
                        "\n\n" +
                        stringResource(AYMR.strings.pref_player_torrents_notice_footer),
                )
            }
            val onConfirm = {
                torrentPreferences.torrServerShownNotice().set(true)
                torrentPreferences.torrServerEnable().set(true)
                showNotice = false
            }
            if (LocalSettingsUiStyle.current == SettingsUiStyle.Aurora) {
                AuroraFrostDialog(
                    onDismiss = { showNotice = false },
                    title = stringResource(AYMR.strings.pref_player_torrents_notice),
                    footer = {
                        AuroraFrostCancel(
                            label = stringResource(MR.strings.action_cancel),
                            onClick = { showNotice = false },
                        )
                        AuroraFrostConfirm(
                            label = stringResource(MR.strings.action_ok),
                            onClick = onConfirm,
                        )
                    },
                ) {
                    dialogContent()
                }
            } else {
                AlertDialog(
                    onDismissRequest = { showNotice = false },
                    title = { Text(stringResource(AYMR.strings.pref_player_torrents_notice)) },
                    text = { dialogContent() },
                    confirmButton = {
                        TextButton(onClick = onConfirm) {
                            Text(stringResource(MR.strings.action_ok))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showNotice = false }) {
                            Text(stringResource(MR.strings.action_cancel))
                        }
                    },
                )
            }
        }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_player_torrents),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = torrentPreferences.torrServerEnable(),
                    title = stringResource(AYMR.strings.pref_player_torrents_enable),
                    subtitle = stringResource(AYMR.strings.pref_player_torrents_summary),
                    onValueChanged = { enabled ->
                        if (!enabled) {
                            TorrentServerService.stop()
                            true
                        } else if (!torrentPreferences.torrServerShownNotice().get()) {
                            showNotice = true
                            false
                        } else {
                            true
                        }
                    },
                ),
                Preference.PreferenceItem.EditTextInfoPreference(
                    preference = torrentPreferences.torrServerPort(),
                    title = stringResource(AYMR.strings.pref_player_torrents_port),
                    subtitle = stringResource(AYMR.strings.pref_player_torrents_port_summary),
                    dialogSubtitle = stringResource(AYMR.strings.pref_player_torrents_port_summary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    validate = ::isValidPort,
                    errorMessage = { stringResource(AYMR.strings.pref_player_torrents_port_error) },
                ),
                Preference.PreferenceItem.MultiLineEditTextPreference(
                    preference = torrentPreferences.torrServerTrackers(),
                    title = stringResource(AYMR.strings.pref_player_torrents_trackers),
                    canBeBlank = true,
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_player_torrents_trackers_reset),
                    onClick = { torrentPreferences.torrServerTrackers().set(TorrentPreferences.DEFAULT_TRACKERS) },
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = torrentPreferences.torrServerProxyMode(),
                    entries = ProxyMode.entries.associateWith { mode ->
                        when (mode) {
                            ProxyMode.None -> stringResource(AYMR.strings.pref_player_torrents_proxy_mode_none)
                            ProxyMode.Tracker -> stringResource(AYMR.strings.pref_player_torrents_proxy_mode_tracker)
                            ProxyMode.Peers -> stringResource(AYMR.strings.pref_player_torrents_proxy_mode_peers)
                            ProxyMode.Full -> stringResource(AYMR.strings.pref_player_torrents_proxy_mode_full)
                        }
                    }.toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_player_torrents_proxy_mode),
                ),
                Preference.PreferenceItem.EditTextInfoPreference(
                    preference = torrentPreferences.torrServerProxyUrl(),
                    title = stringResource(AYMR.strings.pref_player_torrents_proxy_url),
                    dialogSubtitle = stringResource(AYMR.strings.pref_player_torrents_proxy_url_dialog),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    validate = ::isValidProxyUrl,
                    errorMessage = { value ->
                        if (value.isBlank()) {
                            ""
                        } else {
                            stringResource(AYMR.strings.pref_player_torrents_proxy_url_invalid_uri)
                        }
                    },
                ),
            ),
        )
    }

    internal fun isValidPort(value: String): Boolean {
        return value.toIntOrNull()?.let { it in 0..65535 } == true
    }

    internal fun isValidProxyUrl(value: String): Boolean {
        if (value.isBlank()) return true
        val uri = runCatching { value.toUri() }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        return scheme in setOf("http", "https", "socks4", "socks4a", "socks5", "socks5h") && !uri.host.isNullOrBlank()
    }
}

@Composable
private fun DecoderPresetOverviewCard(
    activePreset: DecoderPreset?,
    featureTags: List<String>,
    onSelectPreset: (DecoderPreset) -> Unit,
) {
    val accent = AuroraTheme.colors.accent
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DecoderPreset.entries.forEach { preset ->
                FilterChip(
                    selected = activePreset == preset,
                    onClick = { onSelectPreset(preset) },
                    label = { Text(text = stringResource(preset.titleRes)) },
                )
            }
            if (activePreset == null) {
                FilterChip(
                    selected = true,
                    onClick = {},
                    label = { Text(text = stringResource(AYMR.strings.player_decoder_preset_custom)) },
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activePreset?.let { stringResource(it.titleRes) }
                            ?: stringResource(AYMR.strings.player_decoder_preset_custom),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                    )
                    if (activePreset != null) {
                        Text(
                            text = stringResource(activePreset.batteryImpactRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = activePreset?.let { stringResource(it.summaryRes) }
                        ?: stringResource(AYMR.strings.player_decoder_preset_custom_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    featureTags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
