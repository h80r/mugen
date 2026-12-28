package eu.kanade.presentation.more.settings.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.presentation.components.AuroraFrostCancel
import eu.kanade.presentation.components.AuroraFrostConfirm
import eu.kanade.presentation.components.AuroraFrostDialog
import eu.kanade.presentation.more.settings.LocalSettingsUiStyle
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.SettingsUiStyle
import eu.kanade.presentation.more.settings.screen.anilist.AnilistImportScreen
import eu.kanade.presentation.more.settings.screen.anixart.AnixartImportScreen
import eu.kanade.presentation.more.settings.screen.shikimori.ShikimoriImportScreen
import eu.kanade.tachiyomi.data.export.ExportEntry
import eu.kanade.tachiyomi.data.export.ExportEntry.Companion.toExportEntry
import eu.kanade.tachiyomi.data.export.LibraryExporter
import eu.kanade.tachiyomi.data.export.LibraryExporter.ExportOptions
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.domain.entries.anime.interactor.GetAnimeFavorites
import tachiyomi.domain.entries.manga.interactor.GetMangaFavorites
import tachiyomi.domain.entries.novel.interactor.GetNovelFavorites
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

object SettingsImportExportScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.settings_import_and_export

    @Composable
    override fun getPreferences(): List<Preference> {
        return listOf(
            getLocalBooksGroup(),
            getImportGroup(),
            getExportGroup(),
        )
    }

    @Composable
    private fun getLocalBooksGroup(): Preference.PreferenceGroup {
        val sourcePreferences = remember { Injekt.get<SourcePreferences>() }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_local_books),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = sourcePreferences.importEpubAddToLibrary(),
                    title = stringResource(MR.strings.pref_epub_import_add_to_library),
                    subtitle = stringResource(MR.strings.pref_epub_import_add_to_library_summary),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = sourcePreferences.autoCompileLocalEpubBook(),
                    title = stringResource(AYMR.strings.pref_auto_compile_local_epub_book),
                    subtitle = stringResource(AYMR.strings.pref_auto_compile_local_epub_book_summary),
                ),
            ),
        )
    }

    @Composable
    private fun getImportGroup(): Preference.PreferenceGroup {
        val navigator = LocalNavigator.currentOrThrow

        val anixartImportLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { uri ->
            if (uri != null) {
                // Pass URI string only — Screen must stay Serializable for Voyager state
                // restore (lambda previously caused BadParcelableException on Android 16).
                navigator.push(AnixartImportScreen(uri.toString()))
            }
        }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.anixart_import_preference_group_title),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.anixart_import_title),
                    subtitle = stringResource(AYMR.strings.anixart_import_summary),
                    icon = Icons.Outlined.CloudDownload,
                    onClick = { anixartImportLauncher.launch("*/*") },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.shikimori_import_title),
                    subtitle = stringResource(AYMR.strings.shikimori_import_summary),
                    icon = Icons.Outlined.CloudDownload,
                    onClick = { navigator.push(ShikimoriImportScreen()) },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.anilist_import_title),
                    subtitle = stringResource(AYMR.strings.anilist_import_summary),
                    icon = Icons.Outlined.CloudDownload,
                    onClick = { navigator.push(AnilistImportScreen()) },
                ),
            ),
        )
    }

    @Composable
    private fun getExportGroup(): Preference.PreferenceGroup {
        var showDialog by remember { mutableStateOf(false) }
        var exportOptions by remember {
            mutableStateOf(
                ExportOptions(
                    includeTitle = true,
                    includeType = true,
                    includeAuthor = true,
                    includeArtist = true,
                ),
            )
        }

        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        val getAnimeFavorites = remember { Injekt.get<GetAnimeFavorites>() }
        val getMangaFavorites = remember { Injekt.get<GetMangaFavorites>() }
        val getNovelFavorites = remember { Injekt.get<GetNovelFavorites>() }

        var favorites by remember { mutableStateOf<List<ExportEntry>>(emptyList()) }
        LaunchedEffect(Unit) {
            favorites = getAnimeFavorites.await().map { it.toExportEntry() } +
                getMangaFavorites.await().map { it.toExportEntry() } +
                getNovelFavorites.await().map { it.toExportEntry() }
        }

        val saveFileLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("text/csv"),
        ) { uri ->
            uri?.let {
                scope.launch {
                    LibraryExporter.exportToCsv(
                        context = context,
                        uri = it,
                        favorites = favorites,
                        options = exportOptions,
                        onExportComplete = {
                            scope.launch(Dispatchers.Main) {
                                context.toast(MR.strings.library_exported)
                            }
                        },
                    )
                }
            }
        }

        if (showDialog) {
            ColumnSelectionDialog(
                options = exportOptions,
                onConfirm = { options ->
                    exportOptions = options
                    saveFileLauncher.launch("aniyomi_library.csv")
                },
                onDismissRequest = { showDialog = false },
            )
        }

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.export),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.library_list),
                    onClick = { showDialog = true },
                ),
            ),
        )
    }

    @Composable
    private fun ColumnSelectionDialog(
        options: ExportOptions,
        onConfirm: (ExportOptions) -> Unit,
        onDismissRequest: () -> Unit,
    ) {
        var titleSelected by remember { mutableStateOf(options.includeTitle) }
        var typeSelected by remember { mutableStateOf(options.includeType) }
        var authorSelected by remember { mutableStateOf(options.includeAuthor) }
        var artistSelected by remember { mutableStateOf(options.includeArtist) }

        val dialogContent: @Composable () -> Unit = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = titleSelected,
                        onCheckedChange = { checked ->
                            titleSelected = checked
                            if (!checked) {
                                authorSelected = false
                                artistSelected = false
                                typeSelected = false
                            }
                        },
                    )
                    Text(text = stringResource(MR.strings.title))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = typeSelected,
                        onCheckedChange = { typeSelected = it },
                        enabled = titleSelected,
                    )
                    Text(text = stringResource(AYMR.strings.type))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = authorSelected,
                        onCheckedChange = { authorSelected = it },
                        enabled = titleSelected,
                    )
                    Text(text = stringResource(MR.strings.author))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = artistSelected,
                        onCheckedChange = { artistSelected = it },
                        enabled = titleSelected,
                    )
                    Text(text = stringResource(MR.strings.artist))
                }
            }
        }

        val onSave = {
            onConfirm(
                ExportOptions(
                    includeTitle = titleSelected,
                    includeType = typeSelected,
                    includeAuthor = authorSelected,
                    includeArtist = artistSelected,
                ),
            )
            onDismissRequest()
        }

        if (LocalSettingsUiStyle.current == SettingsUiStyle.Aurora) {
            AuroraFrostDialog(
                onDismiss = onDismissRequest,
                title = stringResource(MR.strings.migration_dialog_what_to_include),
                footer = {
                    AuroraFrostCancel(
                        label = stringResource(MR.strings.action_cancel),
                        onClick = onDismissRequest,
                    )
                    AuroraFrostConfirm(
                        label = stringResource(MR.strings.action_save),
                        onClick = onSave,
                    )
                },
            ) {
                dialogContent()
            }
        } else {
            AlertDialog(
                onDismissRequest = onDismissRequest,
                title = {
                    Text(text = stringResource(MR.strings.migration_dialog_what_to_include))
                },
                text = { dialogContent() },
                confirmButton = {
                    TextButton(onClick = onSave) {
                        Text(text = stringResource(MR.strings.action_save))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissRequest) {
                        Text(text = stringResource(MR.strings.action_cancel))
                    }
                },
            )
        }
    }
}
