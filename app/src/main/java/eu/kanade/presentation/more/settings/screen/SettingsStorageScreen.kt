package eu.kanade.presentation.more.settings.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.core.net.toUri
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.hippo.unifile.UniFile
import eu.kanade.presentation.components.AuroraFrostConfirm
import eu.kanade.presentation.components.AuroraFrostDialog
import eu.kanade.presentation.more.settings.AuroraTopBarIconButton
import eu.kanade.presentation.more.settings.LocalSettingsUiStyle
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.SettingsUiStyle
import eu.kanade.presentation.more.settings.rememberResolvedSettingsUiStyle
import eu.kanade.presentation.more.settings.screen.data.StorageInfo
import eu.kanade.presentation.more.settings.widget.BasePreferenceWidget
import eu.kanade.presentation.more.settings.widget.PrefsHorizontalPadding
import eu.kanade.tachiyomi.data.cache.ChapterCache
import eu.kanade.tachiyomi.ui.storage.StorageTab
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import logcat.LogPriority
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.storage.displayablePath
import tachiyomi.core.common.util.lang.launchNonCancellable
import tachiyomi.core.common.util.lang.withUIContext
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.storage.service.StorageManager
import tachiyomi.domain.storage.service.StoragePreferences
import tachiyomi.domain.storage.service.StorageWriteTestFailure
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

object SettingsStorageScreen : SearchableSettings {

    const val HELP_URL = "https://aniyomi.org/docs/faq/storage"

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.label_storage

    @Composable
    override fun RowScope.AppBarAction() {
        val uriHandler = LocalUriHandler.current
        val uiStyle = rememberResolvedSettingsUiStyle()
        if (uiStyle == SettingsUiStyle.Aurora) {
            AuroraTopBarIconButton(
                onClick = { uriHandler.openUri(HELP_URL) },
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                contentDescription = stringResource(MR.strings.tracking_guide),
            )
        } else {
            IconButton(onClick = { uriHandler.openUri(HELP_URL) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = stringResource(MR.strings.tracking_guide),
                )
            }
        }
    }

    @Composable
    override fun getPreferences(): List<Preference> {
        val storagePreferences = remember { Injekt.get<StoragePreferences>() }

        return listOf(
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.settings_group_location),
                preferenceItems = persistentListOf(
                    getStorageLocationPref(storagePreferences = storagePreferences),
                    Preference.PreferenceItem.InfoPreference(stringResource(MR.strings.pref_storage_location_info)),
                ),
            ),
            getUsageAndCacheGroup(),
        )
    }

    @Composable
    fun storageLocationPicker(
        storageDirPref: tachiyomi.core.common.preference.Preference<String>,
    ): ManagedActivityResultLauncher<Uri?, Uri?> {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val storageManager = remember { Injekt.get<StorageManager>() }
        var storageTestFailure by remember { mutableStateOf<StorageWriteTestFailure?>(null) }

        storageTestFailure?.let { failure ->
            val dialogContent: @Composable () -> Unit = {
                Column {
                    Text(text = stringResource(MR.strings.storage_location_unavailable_message))
                    Text(text = stringResource(MR.strings.storage_location_unavailable_step, failure.step))
                }
            }
            if (LocalSettingsUiStyle.current == SettingsUiStyle.Aurora) {
                AuroraFrostDialog(
                    onDismiss = { storageTestFailure = null },
                    title = stringResource(MR.strings.storage_location_unavailable),
                    footer = {
                        AuroraFrostConfirm(
                            label = stringResource(MR.strings.action_ok),
                            onClick = { storageTestFailure = null },
                        )
                    },
                ) {
                    dialogContent()
                }
            } else {
                AlertDialog(
                    onDismissRequest = { storageTestFailure = null },
                    title = { Text(text = stringResource(MR.strings.storage_location_unavailable)) },
                    text = { dialogContent() },
                    confirmButton = {
                        TextButton(onClick = { storageTestFailure = null }) {
                            Text(text = stringResource(MR.strings.action_ok))
                        }
                    },
                )
            }
        }

        return rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocumentTree(),
        ) { uri ->
            uri?.let { selectedUri ->
                scope.launch {
                    val failure = withContext(Dispatchers.IO) {
                        storageManager.canWriteTo(selectedUri)
                    }

                    if (failure == null) {
                        persistStorageLocation(context, storageDirPref, selectedUri)
                    } else {
                        logcat(LogPriority.WARN, failure.cause) {
                            "Storage write test failed at step '${failure.step}'"
                        }
                        storageTestFailure = failure
                    }
                }
            }
        }
    }

    private fun persistStorageLocation(
        context: Context,
        storageDirPref: tachiyomi.core.common.preference.Preference<String>,
        uri: Uri,
    ) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION

        try {
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (e: SecurityException) {
            logcat(priority = LogPriority.ERROR, throwable = e)
            context.toast(MR.strings.file_picker_uri_permission_unsupported)
            return
        }

        UniFile.fromUri(context, uri)?.let {
            storageDirPref.set(it.uri.toString())
        }
    }

    @Composable
    fun storageLocationText(
        storageDirPref: tachiyomi.core.common.preference.Preference<String>,
    ): String {
        val context = LocalContext.current
        val storageDir by storageDirPref.collectAsState()

        if (!storageDirPref.isSet()) {
            return stringResource(MR.strings.no_location_set)
        }

        return remember(storageDir) {
            val file = UniFile.fromUri(context, storageDir.toUri())
            file?.displayablePath
        } ?: stringResource(MR.strings.invalid_location, storageDir)
    }

    @Composable
    private fun getStorageLocationPref(
        storagePreferences: StoragePreferences,
    ): Preference.PreferenceItem.TextPreference {
        val context = LocalContext.current
        val pickStorageLocation = storageLocationPicker(storagePreferences.baseStorageDirectory())

        return Preference.PreferenceItem.TextPreference(
            title = stringResource(MR.strings.pref_storage_location),
            subtitle = storageLocationText(storagePreferences.baseStorageDirectory()),
            onClick = {
                try {
                    pickStorageLocation.launch(null)
                } catch (e: ActivityNotFoundException) {
                    context.toast(MR.strings.file_picker_error)
                }
            },
        )
    }

    @Composable
    private fun getUsageAndCacheGroup(): Preference.PreferenceGroup {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val libraryPreferences = remember { Injekt.get<LibraryPreferences>() }

        val chapterCache = remember { Injekt.get<ChapterCache>() }
        var cacheReadableSizeSema by remember { mutableIntStateOf(0) }
        val cacheReadableSize = remember(cacheReadableSizeSema) { chapterCache.readableSize }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_usage_and_cache),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.CustomPreference(
                    title = stringResource(MR.strings.pref_storage_usage),
                ) {
                    BasePreferenceWidget(
                        subcomponent = {
                            StorageInfo(
                                modifier = Modifier.padding(horizontal = PrefsHorizontalPadding),
                            )
                        },
                    )
                },

                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.settings_storage_by_title),
                    icon = Icons.Outlined.Storage,
                    onClick = {
                        navigator.push(StorageTab)
                    },
                ),

                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_clear_chapter_cache),
                    subtitle = stringResource(MR.strings.used_cache, cacheReadableSize),
                    onClick = {
                        scope.launchNonCancellable {
                            try {
                                val deletedFiles = chapterCache.clear()
                                withUIContext {
                                    context.toast(context.stringResource(MR.strings.cache_deleted, deletedFiles))
                                    cacheReadableSizeSema++
                                }
                            } catch (e: Throwable) {
                                this@SettingsStorageScreen.logcat(LogPriority.ERROR, e)
                                withUIContext { context.toast(MR.strings.cache_delete_error) }
                            }
                        }
                    },
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = libraryPreferences.autoClearItemCache(),
                    title = stringResource(AYMR.strings.pref_auto_clear_chapter_cache),
                ),
            ),
        )
    }
}
