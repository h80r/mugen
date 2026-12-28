package eu.kanade.presentation.more.settings.screen

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.base.BasePreferences
import eu.kanade.domain.extension.anime.interactor.TrustAnimeExtension
import eu.kanade.domain.extension.manga.interactor.TrustMangaExtension
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.AuroraFrostCancel
import eu.kanade.presentation.components.AuroraFrostConfirm
import eu.kanade.presentation.components.AuroraFrostDialog
import eu.kanade.presentation.more.settings.LocalSettingsUiStyle
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.SettingsUiStyle
import eu.kanade.presentation.more.settings.screen.browse.AnimeExtensionStoreScreen
import eu.kanade.presentation.more.settings.screen.browse.MangaExtensionStoreScreen
import eu.kanade.presentation.more.settings.screen.browse.NovelExtensionStoreScreen
import eu.kanade.tachiyomi.extension.novel.NovelPluginSourceFactory
import eu.kanade.tachiyomi.util.system.AuthenticatorUtil.authenticate
import eu.kanade.tachiyomi.util.system.isDhizukuInstalled
import eu.kanade.tachiyomi.util.system.isShizukuInstalled
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableMap
import mihon.domain.extensionrepo.anime.interactor.GetAnimeExtensionRepoCount
import mihon.domain.extensionrepo.manga.interactor.GetMangaExtensionRepoCount
import mihon.domain.extensionrepo.novel.interactor.GetNovelExtensionRepoCount
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.lang.launchNonCancellable
import tachiyomi.core.common.util.lang.withUIContext
import tachiyomi.data.extension.novel.NovelPluginKeyValueStore
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.collectAsStateWithLifecycle
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

object SettingsBrowseScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.settings_sources_and_extensions

    @Composable
    override fun getPreferences(): List<Preference> {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow

        val sourcePreferences = remember { Injekt.get<SourcePreferences>() }
        val uiPreferences = remember { Injekt.get<UiPreferences>() }

        val getMangaExtensionRepoCount = remember { Injekt.get<GetMangaExtensionRepoCount>() }
        val getAnimeExtensionRepoCount = remember { Injekt.get<GetAnimeExtensionRepoCount>() }
        val getNovelExtensionRepoCount = remember { Injekt.get<GetNovelExtensionRepoCount>() }

        val mangaReposCount by getMangaExtensionRepoCount.subscribe().collectAsStateWithLifecycle(0)
        val animeReposCount by getAnimeExtensionRepoCount.subscribe().collectAsStateWithLifecycle(0)
        val novelReposCount by getNovelExtensionRepoCount.subscribe().collectAsStateWithLifecycle(0)

        return listOf(
            getExtensionsGroup(basePreferences = remember { Injekt.get<BasePreferences>() }),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.label_extension_stores),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(AYMR.strings.label_anime_extension_repos),
                        subtitle = pluralStringResource(
                            MR.plurals.num_repos,
                            animeReposCount,
                            animeReposCount,
                        ),
                        onClick = {
                            navigator.push(AnimeExtensionStoreScreen())
                        },
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(AYMR.strings.label_manga_extension_repos),
                        subtitle = pluralStringResource(
                            MR.plurals.num_repos,
                            mangaReposCount,
                            mangaReposCount,
                        ),
                        onClick = {
                            navigator.push(MangaExtensionStoreScreen())
                        },
                    ),
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(AYMR.strings.label_novel_extension_repos),
                        subtitle = pluralStringResource(
                            MR.plurals.num_repos,
                            novelReposCount,
                            novelReposCount,
                        ),
                        onClick = {
                            navigator.push(NovelExtensionStoreScreen())
                        },
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.settings_group_browsing),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.hideInAnimeLibraryItems(),
                        title = stringResource(AYMR.strings.pref_hide_in_anime_library_items),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.hideInMangaLibraryItems(),
                        title = stringResource(AYMR.strings.pref_hide_in_manga_library_items),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.hideInNovelLibraryItems(),
                        title = stringResource(AYMR.strings.pref_hide_in_novel_library_items),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.titleCarouselEnabled(),
                        title = stringResource(AYMR.strings.pref_title_carousel_enabled),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.verticalPinnedLayout(),
                        title = stringResource(AYMR.strings.pref_vertical_pinned_layout),
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(AYMR.strings.feed),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = uiPreferences.hideFeedTab(),
                        title = stringResource(AYMR.strings.pref_feed_hide_tab),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = uiPreferences.feedTabInFront(),
                        title = stringResource(AYMR.strings.pref_feed_tab_in_front),
                    ),
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.hideInLibraryFeedItems(),
                        title = stringResource(AYMR.strings.pref_feed_hide_in_library_items),
                    ),
                ),
            ),
            Preference.PreferenceGroup(
                title = stringResource(MR.strings.pref_category_nsfw_content),
                preferenceItems = persistentListOf(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.showNsfwSource(),
                        title = stringResource(MR.strings.pref_show_nsfw_source),
                        subtitle = stringResource(MR.strings.requires_app_restart),
                        onValueChanged = {
                            (context as FragmentActivity).authenticate(
                                title = context.stringResource(MR.strings.pref_category_nsfw_content),
                            )
                        },
                    ),
                    Preference.PreferenceItem.InfoPreference(
                        stringResource(MR.strings.parental_controls_info),
                    ),
                ),
            ),
        )
    }

    @Composable
    private fun getExtensionsGroup(
        basePreferences: BasePreferences,
    ): Preference.PreferenceGroup {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val uriHandler = LocalUriHandler.current
        val extensionInstallerPref = basePreferences.extensionInstaller()
        var shizukuMissing by remember { mutableStateOf(false) }
        var dhizukuMissing by remember { mutableStateOf(false) }
        val autoUpdatePref = basePreferences.autoUpdateExtensions()
        val installer by extensionInstallerPref.collectAsState()
        var autoUpdateSecurityNotice by remember { mutableStateOf(false) }
        val trustAnimeExtension = remember { Injekt.get<TrustAnimeExtension>() }
        val trustMangaExtension = remember { Injekt.get<TrustMangaExtension>() }
        val novelPluginKeyValueStore = remember { Injekt.get<NovelPluginKeyValueStore>() }
        val novelPluginSourceFactory = remember { Injekt.get<NovelPluginSourceFactory>() }

        if (shizukuMissing) {
            val dismiss = { shizukuMissing = false }
            val dialogContent: @Composable () -> Unit = {
                Text(
                    text = stringResource(MR.strings.ext_installer_shizuku_unavailable_dialog),
                )
            }
            if (LocalSettingsUiStyle.current == SettingsUiStyle.Aurora) {
                AuroraFrostDialog(
                    onDismiss = dismiss,
                    title = stringResource(MR.strings.ext_installer_shizuku),
                    footer = {
                        AuroraFrostCancel(
                            label = stringResource(MR.strings.action_cancel),
                            onClick = dismiss,
                        )
                        AuroraFrostConfirm(
                            label = stringResource(MR.strings.action_ok),
                            onClick = {
                                dismiss()
                                uriHandler.openUri("https://shizuku.rikka.app/download")
                            },
                        )
                    },
                ) {
                    dialogContent()
                }
            } else {
                AlertDialog(
                    onDismissRequest = dismiss,
                    title = { Text(text = stringResource(MR.strings.ext_installer_shizuku)) },
                    text = { dialogContent() },
                    dismissButton = {
                        TextButton(onClick = dismiss) {
                            Text(text = stringResource(MR.strings.action_cancel))
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                dismiss()
                                uriHandler.openUri("https://shizuku.rikka.app/download")
                            },
                        ) {
                            Text(text = stringResource(MR.strings.action_ok))
                        }
                    },
                )
            }
        }
        if (dhizukuMissing) {
            val dismiss = { dhizukuMissing = false }
            val dialogContent: @Composable () -> Unit = {
                Text(
                    text = stringResource(MR.strings.ext_installer_dhizuku_unavailable_dialog),
                )
            }
            if (LocalSettingsUiStyle.current == SettingsUiStyle.Aurora) {
                AuroraFrostDialog(
                    onDismiss = dismiss,
                    title = stringResource(MR.strings.ext_installer_dhizuku),
                    footer = {
                        AuroraFrostCancel(
                            label = stringResource(MR.strings.action_cancel),
                            onClick = dismiss,
                        )
                        AuroraFrostConfirm(
                            label = stringResource(MR.strings.action_ok),
                            onClick = {
                                dismiss()
                                uriHandler.openUri("https://github.com/iamr0s/Dhizuku")
                            },
                        )
                    },
                ) {
                    dialogContent()
                }
            } else {
                AlertDialog(
                    onDismissRequest = dismiss,
                    title = { Text(text = stringResource(MR.strings.ext_installer_dhizuku)) },
                    text = { dialogContent() },
                    dismissButton = {
                        TextButton(onClick = dismiss) {
                            Text(text = stringResource(MR.strings.action_cancel))
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                dismiss()
                                uriHandler.openUri("https://github.com/iamr0s/Dhizuku")
                            },
                        ) {
                            Text(text = stringResource(MR.strings.action_ok))
                        }
                    },
                )
            }
        }
        if (autoUpdateSecurityNotice) {
            val dismiss = { autoUpdateSecurityNotice = false }
            val dialogContent: @Composable () -> Unit = {
                Text(
                    text = stringResource(MR.strings.ext_auto_update_security_dialog),
                )
            }
            if (LocalSettingsUiStyle.current == SettingsUiStyle.Aurora) {
                AuroraFrostDialog(
                    onDismiss = dismiss,
                    title = stringResource(MR.strings.ext_auto_update_security_title),
                    footer = {
                        AuroraFrostCancel(
                            label = stringResource(MR.strings.action_cancel),
                            onClick = dismiss,
                        )
                        AuroraFrostConfirm(
                            label = stringResource(MR.strings.action_ok),
                            onClick = {
                                dismiss()
                                autoUpdatePref.set(true)
                            },
                        )
                    },
                ) {
                    dialogContent()
                }
            } else {
                AlertDialog(
                    onDismissRequest = dismiss,
                    title = { Text(text = stringResource(MR.strings.ext_auto_update_security_title)) },
                    text = { dialogContent() },
                    dismissButton = {
                        TextButton(onClick = dismiss) {
                            Text(text = stringResource(MR.strings.action_cancel))
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                dismiss()
                                autoUpdatePref.set(true)
                            },
                        ) {
                            Text(text = stringResource(MR.strings.action_ok))
                        }
                    },
                )
            }
        }
        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.label_extensions),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = extensionInstallerPref,
                    entries = extensionInstallerPref.entries
                        .associateWith { stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(MR.strings.ext_installer_pref),
                    onValueChanged = {
                        if (it == BasePreferences.ExtensionInstaller.SHIZUKU &&
                            !context.isShizukuInstalled
                        ) {
                            shizukuMissing = true
                            false
                        } else if (it == BasePreferences.ExtensionInstaller.DHIZUKU &&
                            !context.isDhizukuInstalled
                        ) {
                            dhizukuMissing = true
                            false
                        } else {
                            // Silent updates only exist for privately installed extensions; any
                            // other installer needs a system dialog per install.
                            if (it != BasePreferences.ExtensionInstaller.PRIVATE) {
                                autoUpdatePref.set(false)
                            }
                            true
                        }
                    },
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = autoUpdatePref,
                    title = stringResource(MR.strings.ext_auto_update_pref),
                    subtitle = stringResource(MR.strings.ext_auto_update_pref_summary),
                    enabled = installer == BasePreferences.ExtensionInstaller.PRIVATE,
                    onValueChanged = { enabled ->
                        if (enabled) {
                            // Confirm through the security notice instead of flipping the switch.
                            autoUpdateSecurityNotice = true
                            false
                        } else {
                            true
                        }
                    },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.ext_revoke_trust),
                    onClick = {
                        trustMangaExtension.revokeAll()
                        trustAnimeExtension.revokeAll()
                        context.toast(MR.strings.requires_app_restart)
                    },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_clear_novel_plugin_cache),
                    subtitle = stringResource(AYMR.strings.pref_clear_novel_plugin_cache_summary),
                    onClick = {
                        scope.launchNonCancellable {
                            val success = runCatching {
                                novelPluginKeyValueStore.clearAll()
                                novelPluginSourceFactory.clearRuntimeCaches()
                            }.isSuccess
                            withUIContext {
                                context.toast(
                                    if (success) {
                                        AYMR.strings.novel_plugin_cache_cleared
                                    } else {
                                        MR.strings.cache_delete_error
                                    },
                                )
                            }
                        }
                    },
                ),
            ),
        )
    }
}
