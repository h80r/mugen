package eu.kanade.presentation.more.settings.screen

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.entries.translation.googleTranslationSourceLanguageFamilyOptions
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.translation.AiTranslationSettingsScreen
import eu.kanade.tachiyomi.ui.player.settings.SubtitlePreferences
import eu.kanade.tachiyomi.ui.reader.novel.dictionary.NovelDictionaryHistory
import eu.kanade.tachiyomi.ui.reader.novel.dictionary.NovelDictionaryHistoryScreen
import eu.kanade.tachiyomi.ui.reader.novel.dictionary.StarDictManager
import eu.kanade.tachiyomi.ui.reader.novel.setting.NovelReaderPreferences
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.util.Locale

/** Everything that translates or explains words, for manga, novels, videos and title screens. */
object SettingsTranslationScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.settings_translation_and_dictionary

    @Composable
    override fun getPreferences(): List<Preference> {
        val novelPreferences = remember { Injekt.get<NovelReaderPreferences>() }
        val subtitlePreferences = remember { Injekt.get<SubtitlePreferences>() }
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        return listOf(
            getAiTranslationGroup(novelPreferences),
            getGoogleTranslationGroup(novelPreferences),
            getSubtitlesGroup(subtitlePreferences),
            getTitleScreensGroup(uiPreferences),
            getSelectedTextGroup(novelPreferences),
            getDictionaryGroup(novelPreferences),
        )
    }

    @Composable
    private fun getAiTranslationGroup(prefs: NovelReaderPreferences): Preference.PreferenceGroup {
        val googleTranslationEnabled by prefs.googleTranslationEnabled().collectAsState()
        val navigator = LocalNavigator.currentOrThrow
        val items = persistentListOf(
            Preference.PreferenceItem.SwitchPreference(
                preference = prefs.geminiEnabled(),
                title = stringResource(AYMR.strings.novel_reader_gemini_enabled),
                subtitle = stringResource(AYMR.strings.novel_reader_gemini_enabled_summary),
                enabled = !googleTranslationEnabled,
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(AYMR.strings.ai_translation_title),
                subtitle = stringResource(AYMR.strings.ai_translation_subtitle),
                onClick = { navigator.push(AiTranslationSettingsScreen()) },
            ),
        )

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.novel_reader_gemini_section_title),
            preferenceItems = items,
        )
    }

    @Composable
    private fun getGoogleTranslationGroup(prefs: NovelReaderPreferences): Preference.PreferenceGroup {
        val aiEnabled by prefs.geminiEnabled().collectAsState()
        val googleTranslationEnabled by prefs.googleTranslationEnabled().collectAsState()
        val items = mutableListOf<Preference.PreferenceItem<out Any>>(
            Preference.PreferenceItem.SwitchPreference(
                preference = prefs.googleTranslationEnabled(),
                title = stringResource(AYMR.strings.novel_reader_google_translate_enable),
                subtitle = stringResource(AYMR.strings.novel_reader_google_translate_enable_summary),
                enabled = !aiEnabled,
            ),
        )

        if (googleTranslationEnabled) {
            items += Preference.PreferenceItem.EditTextInfoPreference(
                preference = prefs.googleTranslationSourceLang(),
                dialogSubtitle = null,
                title = stringResource(AYMR.strings.novel_reader_google_translate_source),
                subtitle = "%s",
            )
            items += Preference.PreferenceItem.EditTextInfoPreference(
                preference = prefs.googleTranslationTargetLang(),
                dialogSubtitle = null,
                title = stringResource(AYMR.strings.novel_reader_google_translate_target),
                subtitle = "%s",
            )
            items += Preference.PreferenceItem.SwitchPreference(
                preference = prefs.googleTranslationAutoStart(),
                title = stringResource(AYMR.strings.novel_reader_google_translate_auto_start),
            )
        }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.novel_reader_google_translate),
            preferenceItems = items.toImmutableList(),
        )
    }

    @Composable
    private fun getSubtitlesGroup(subtitlePreferences: SubtitlePreferences): Preference.PreferenceGroup {
        val subtitleTranslationEnabled = subtitlePreferences.subtitleTranslationEnabled()
        val isTranslationEnabled by subtitleTranslationEnabled.collectAsState()
        val subtitleTranslationProvider = subtitlePreferences.subtitleTranslationProvider()
        val activeTranslationProvider by subtitleTranslationProvider.collectAsState()
        val subtitleTranslationSourceLanguage = subtitlePreferences.subtitleTranslationSourceLanguage()
        val subtitleTranslationTargetLanguage = subtitlePreferences.subtitleTranslationTargetLanguage()
        val subtitleTranslationAllowAi = subtitlePreferences.subtitleTranslationAllowAiProviders()
        val subtitleTranslationCache = subtitlePreferences.subtitleTranslationCacheEnabled()

        val items = buildList<Preference.PreferenceItem<out Any>> {
            add(
                Preference.PreferenceItem.SwitchPreference(
                    preference = subtitleTranslationEnabled,
                    title = stringResource(AYMR.strings.pref_player_subtitle_translation),
                    subtitle = stringResource(AYMR.strings.pref_player_subtitle_translation_summary),
                ),
            )
            if (isTranslationEnabled) {
                add(
                    Preference.PreferenceItem.ListPreference(
                        preference = subtitleTranslationProvider,
                        entries = persistentMapOf(
                            "google" to stringResource(AYMR.strings.player_subtitle_translation_provider_google),
                            "ai" to stringResource(AYMR.strings.player_subtitle_translation_provider_ai),
                        ),
                        title = stringResource(AYMR.strings.pref_player_subtitle_translation_provider),
                        subtitle = "%s",
                        onValueChanged = { value ->
                            value == "google" || value == "ai"
                        },
                    ),
                )
                if (activeTranslationProvider == "ai") {
                    add(
                        Preference.PreferenceItem.InfoPreference(
                            title = stringResource(AYMR.strings.pref_player_subtitle_translation_ai_info),
                        ),
                    )
                } else {
                    add(
                        Preference.PreferenceItem.InfoPreference(
                            title = stringResource(AYMR.strings.pref_player_subtitle_translation_google_info),
                        ),
                    )
                }
                add(
                    Preference.PreferenceItem.EditTextInfoPreference(
                        preference = subtitleTranslationSourceLanguage,
                        dialogSubtitle = stringResource(
                            AYMR.strings.pref_player_subtitle_translation_source_lang_summary,
                        ),
                        title = stringResource(AYMR.strings.pref_player_subtitle_translation_source_lang),
                    ),
                )
                add(
                    Preference.PreferenceItem.EditTextInfoPreference(
                        preference = subtitleTranslationTargetLanguage,
                        dialogSubtitle = stringResource(
                            AYMR.strings.pref_player_subtitle_translation_target_lang_summary,
                        ),
                        title = stringResource(AYMR.strings.pref_player_subtitle_translation_target_lang),
                    ),
                )
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = subtitleTranslationAllowAi,
                        title = stringResource(AYMR.strings.pref_player_subtitle_translation_allow_ai),
                        subtitle = stringResource(AYMR.strings.pref_player_subtitle_translation_allow_ai_summary),
                    ),
                )
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = subtitleTranslationCache,
                        title = stringResource(AYMR.strings.pref_player_subtitle_translation_cache),
                    ),
                )
            }
        }.toImmutableList()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_player_subtitle_translation),
            preferenceItems = items,
        )
    }

    @Composable
    private fun getTitleScreensGroup(uiPreferences: UiPreferences): Preference.PreferenceGroup {
        val auroraEntryTranslationPref = uiPreferences.auroraEntryTranslationEnabled()
        val auroraEntryTranslationLanguagesPref = uiPreferences.auroraEntryTranslationSourceLanguages()
        val auroraEntryTranslationEnabled by auroraEntryTranslationPref.collectAsState()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_title_screens),
            preferenceItems = buildList<Preference.PreferenceItem<out Any>> {
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = auroraEntryTranslationPref,
                        title = stringResource(AYMR.strings.pref_aurora_entry_translation),
                        subtitle = stringResource(AYMR.strings.pref_aurora_entry_translation_summary),
                    ),
                )
                if (auroraEntryTranslationEnabled) {
                    add(
                        Preference.PreferenceItem.MultiSelectListPreference(
                            preference = auroraEntryTranslationLanguagesPref,
                            entries = googleTranslationSourceLanguageFamilyOptions()
                                .associate { it.code to it.label }
                                .toImmutableMap(),
                            title = stringResource(AYMR.strings.pref_aurora_entry_translation_source_languages),
                            subtitle = stringResource(
                                AYMR.strings.pref_aurora_entry_translation_source_languages_summary,
                            ),
                        ),
                    )
                }
            }.toPersistentList(),
        )
    }

    @Composable
    private fun getSelectedTextGroup(prefs: NovelReaderPreferences): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_selected_text),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = prefs.selectedTextTranslationEnabled(),
                    title = stringResource(AYMR.strings.novel_reader_selected_text_translation_enabled),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = prefs.selectedTextTranslationTargetLanguage(),
                    title = stringResource(AYMR.strings.novel_reader_selected_text_translation_target_language),
                    entries = dictionaryLanguages(),
                ),
            ),
        )
    }

    @Composable
    private fun getDictionaryGroup(prefs: NovelReaderPreferences): Preference.PreferenceGroup {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        val dictionaryLanguages = dictionaryLanguages()

        var installedRevision by rememberSaveable { mutableIntStateOf(0) }
        val installedDictionaries = remember(installedRevision) {
            StarDictManager.listInstalled(context)
        }
        val disabledIdsPref = remember { prefs.novelDictionaryDisabledOfflineIds() }
        val disabledIdsRaw by disabledIdsPref.collectAsState()
        val disabledIds = remember(disabledIdsRaw) {
            disabledIdsRaw.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toSet()
        }

        val importDictionaryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments(),
        ) { uris ->
            if (uris.isEmpty()) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                val result = StarDictManager.importFromUris(context, uris)
                withContext(Dispatchers.Main) {
                    result
                        .onSuccess { installed ->
                            installedRevision += 1
                            context.toast(
                                context.stringResource(
                                    AYMR.strings.novel_reader_dictionary_import_success,
                                    installed.bookname,
                                    installed.wordCount.toString(),
                                ),
                            )
                        }
                        .onFailure {
                            context.toast(context.stringResource(AYMR.strings.novel_reader_dictionary_import_failed))
                        }
                }
            }
        }

        val exportHistoryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                val result = NovelDictionaryHistory.exportTo(context, uri)
                withContext(Dispatchers.Main) {
                    result
                        .onSuccess { count ->
                            context.toast(
                                context.stringResource(
                                    AYMR.strings.novel_reader_dictionary_history_export_success,
                                    count,
                                ),
                            )
                        }
                        .onFailure {
                            context.toast(context.stringResource(AYMR.strings.novel_reader_dictionary_history_failed))
                        }
                }
            }
        }

        val importHistoryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch(Dispatchers.IO) {
                val result = NovelDictionaryHistory.importFrom(context, uri)
                withContext(Dispatchers.Main) {
                    result
                        .onSuccess { count ->
                            context.toast(
                                context.stringResource(
                                    AYMR.strings.novel_reader_dictionary_history_import_success,
                                    count,
                                ),
                            )
                        }
                        .onFailure {
                            context.toast(context.stringResource(AYMR.strings.novel_reader_dictionary_history_failed))
                        }
                }
            }
        }

        val items = mutableListOf<Preference.PreferenceItem<out Any>>()
        items += Preference.PreferenceItem.SwitchPreference(
            preference = prefs.novelDictionaryEnabled(),
            title = stringResource(AYMR.strings.novel_reader_dictionary_enabled),
            subtitle = stringResource(AYMR.strings.novel_reader_dictionary_enabled_summary),
        )
        items += Preference.PreferenceItem.ListPreference(
            preference = prefs.novelDictionarySource(),
            title = stringResource(AYMR.strings.novel_reader_dictionary_source_mode),
            entries = kotlinx.collections.immutable.persistentMapOf(
                "ONLINE" to stringResource(AYMR.strings.novel_reader_dictionary_source_online),
                "OFFLINE" to stringResource(AYMR.strings.novel_reader_dictionary_source_offline),
                "OFFLINE_FIRST" to stringResource(AYMR.strings.novel_reader_dictionary_source_offline_first),
                "ONLINE_FIRST" to stringResource(AYMR.strings.novel_reader_dictionary_source_online_first),
            ),
        )
        items += Preference.PreferenceItem.ListPreference(
            preference = prefs.novelDictionaryTargetLanguage(),
            title = stringResource(AYMR.strings.novel_reader_dictionary_target_language),
            entries = dictionaryLanguages,
        )
        items += Preference.PreferenceItem.TextPreference(
            title = stringResource(AYMR.strings.novel_reader_dictionary_import),
            subtitle = stringResource(AYMR.strings.novel_reader_dictionary_import_summary),
            onClick = { importDictionaryLauncher.launch(arrayOf("*/*")) },
        )
        if (installedDictionaries.isEmpty()) {
            items += Preference.PreferenceItem.InfoPreference(
                title = stringResource(AYMR.strings.novel_reader_dictionary_imported_empty),
            )
        } else {
            installedDictionaries.forEach { dictionary ->
                items += Preference.PreferenceItem.TextPreference(
                    title = dictionary.bookname,
                    subtitle = stringResource(
                        AYMR.strings.novel_reader_dictionary_word_count,
                        dictionary.wordCount,
                    ) + " · " + Formatter.formatFileSize(context, dictionary.sizeBytes),
                    widget = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = dictionary.id !in disabledIds,
                                onCheckedChange = { enabled ->
                                    val updated = if (enabled) {
                                        disabledIds - dictionary.id
                                    } else {
                                        disabledIds + dictionary.id
                                    }
                                    disabledIdsPref.set(updated.joinToString(","))
                                },
                            )
                            IconButton(
                                onClick = {
                                    StarDictManager.delete(context, dictionary.id)
                                    disabledIdsPref.set((disabledIds - dictionary.id).joinToString(","))
                                    installedRevision += 1
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = stringResource(AYMR.strings.novel_reader_dictionary_delete),
                                )
                            }
                        }
                    },
                )
            }
        }
        val navigator = LocalNavigator.currentOrThrow
        items += Preference.PreferenceItem.SwitchPreference(
            preference = prefs.novelDictionaryQuickAccess(),
            title = stringResource(AYMR.strings.novel_reader_dictionary_quick_access),
            subtitle = stringResource(AYMR.strings.novel_reader_dictionary_quick_access_summary),
        )
        items += Preference.PreferenceItem.TextPreference(
            title = stringResource(AYMR.strings.novel_reader_dictionary_history),
            subtitle = stringResource(AYMR.strings.novel_reader_dictionary_history_summary),
            onClick = { navigator.push(NovelDictionaryHistoryScreen()) },
        )
        items += Preference.PreferenceItem.TextPreference(
            title = stringResource(AYMR.strings.novel_reader_dictionary_history_export),
            onClick = { exportHistoryLauncher.launch("novel-dictionary-history.json") },
        )
        items += Preference.PreferenceItem.TextPreference(
            title = stringResource(AYMR.strings.novel_reader_dictionary_history_import),
            onClick = { importHistoryLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
        )

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.novel_reader_dictionary_section),
            preferenceItems = items.toImmutableList(),
        )
    }

    @Composable
    private fun dictionaryLanguages(): ImmutableMap<String, String> {
        val displayLocale = LocalLocale.current.platformLocale
        return listOf("en", "ru", "ja", "zh", "ko", "es", "fr", "de", "it", "pt")
            .associateWith { Locale.forLanguageTag(it).getDisplayLanguage(displayLocale) }
            .toImmutableMap()
    }
}
