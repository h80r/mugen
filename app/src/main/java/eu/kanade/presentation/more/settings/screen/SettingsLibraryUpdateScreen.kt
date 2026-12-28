package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.more.settings.CUSTOM_UPDATE_INTERVAL_ENTRY
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.PreferenceItem
import eu.kanade.presentation.more.settings.customUpdateIntervalSubtitle
import eu.kanade.presentation.more.settings.widget.CustomUpdateIntervalDialog
import eu.kanade.presentation.more.settings.widget.TriStateListDialog
import eu.kanade.tachiyomi.data.library.anime.AnimeLibraryUpdateJob
import eu.kanade.tachiyomi.data.library.anime.AnimeMetadataUpdateJob
import eu.kanade.tachiyomi.data.library.manga.MangaLibraryUpdateJob
import eu.kanade.tachiyomi.data.library.manga.MangaMetadataUpdateJob
import eu.kanade.tachiyomi.data.library.novel.NovelLibraryUpdateJob
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.launch
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.domain.category.anime.interactor.GetAnimeCategories
import tachiyomi.domain.category.manga.interactor.GetMangaCategories
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.category.novel.interactor.GetNovelCategories
import tachiyomi.domain.category.novel.model.NovelCategory
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.library.service.LibraryPreferences.Companion.DEVICE_CHARGING
import tachiyomi.domain.library.service.LibraryPreferences.Companion.DEVICE_NETWORK_NOT_METERED
import tachiyomi.domain.library.service.LibraryPreferences.Companion.DEVICE_ONLY_ON_WIFI
import tachiyomi.domain.library.service.LibraryPreferences.Companion.ENTRY_HAS_UNVIEWED
import tachiyomi.domain.library.service.LibraryPreferences.Companion.ENTRY_NON_COMPLETED
import tachiyomi.domain.library.service.LibraryPreferences.Companion.ENTRY_NON_VIEWED
import tachiyomi.domain.library.service.LibraryPreferences.Companion.ENTRY_OUTSIDE_RELEASE_PERIOD
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsStateWithLifecycle
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** Which interval preference opened the custom-interval slider dialog. */
private enum class UpdateIntervalTarget {
    GLOBAL,
    ANIME,
    MANGA,
    NOVEL,
}

object SettingsLibraryUpdateScreen : SearchableSettings {

    @Composable
    @ReadOnlyComposable
    override fun getTitleRes() = AYMR.strings.settings_automatic_update

    @Composable
    override fun getPreferences(): List<Preference> {
        val getCategories = remember { Injekt.get<GetMangaCategories>() }
        val allCategories by getCategories.subscribe().collectAsStateWithLifecycle(initialValue = emptyList())
        val getAnimeCategories = remember { Injekt.get<GetAnimeCategories>() }
        val allAnimeCategories by getAnimeCategories.subscribe().collectAsStateWithLifecycle(initialValue = emptyList())
        val getNovelCategories = remember { Injekt.get<GetNovelCategories>() }
        val allNovelCategories by getNovelCategories.subscribe().collectAsStateWithLifecycle(initialValue = emptyList())
        val libraryPreferences = remember { Injekt.get<LibraryPreferences>() }

        return getGlobalUpdateItems(
            allMangaCategories = allCategories,
            allAnimeCategories = allAnimeCategories,
            allNovelCategories = allNovelCategories.toCategoryList(),
            libraryPreferences = libraryPreferences,
        ) + getPacingItem() + getRefreshCoversItem() + getSeasonBehaviorGroup(libraryPreferences)
    }

    @Composable
    private fun getGlobalUpdateItems(
        allMangaCategories: List<Category>,
        allAnimeCategories: List<Category>,
        allNovelCategories: List<Category>,
        libraryPreferences: LibraryPreferences,
    ): List<Preference> {
        val context = LocalContext.current

        val autoUpdateIntervalPref = libraryPreferences.autoUpdateInterval()
        val autoUpdateInterval by autoUpdateIntervalPref.collectAsStateWithLifecycle()
        val animeAutoUpdateIntervalPref = libraryPreferences.animeUpdateInterval()
        val mangaAutoUpdateIntervalPref = libraryPreferences.mangaUpdateInterval()
        val novelAutoUpdateIntervalPref = libraryPreferences.novelUpdateInterval()
        val animeUpdateInterval by animeAutoUpdateIntervalPref.collectAsStateWithLifecycle()
        val mangaUpdateInterval by mangaAutoUpdateIntervalPref.collectAsStateWithLifecycle()
        val novelUpdateInterval by novelAutoUpdateIntervalPref.collectAsStateWithLifecycle()
        var customIntervalTarget by rememberSaveable { mutableStateOf<UpdateIntervalTarget?>(null) }
        val autoUpdateDeviceRestrictionsPref = libraryPreferences.autoUpdateDeviceRestrictions()
        val autoUpdateWifiAndChargingOnlyPref = libraryPreferences.autoUpdateWifiAndChargingOnly()
        val autoUpdateWifiAndChargingOnly by autoUpdateWifiAndChargingOnlyPref.collectAsStateWithLifecycle()

        val animeAutoUpdateCategoriesPref = libraryPreferences.animeUpdateCategories()
        val animeAutoUpdateCategoriesExcludePref =
            libraryPreferences.animeUpdateCategoriesExclude()

        val includedAnime by animeAutoUpdateCategoriesPref.collectAsStateWithLifecycle()
        val excludedAnime by animeAutoUpdateCategoriesExcludePref.collectAsStateWithLifecycle()
        var showAnimeCategoriesDialog by rememberSaveable { mutableStateOf(false) }
        if (showAnimeCategoriesDialog) {
            TriStateListDialog(
                title = stringResource(AYMR.strings.anime_categories),
                message = stringResource(AYMR.strings.pref_anime_library_update_categories_details),
                items = allAnimeCategories,
                initialChecked = includedAnime.mapNotNull { id -> allAnimeCategories.find { it.id.toString() == id } },
                initialInversed = excludedAnime.mapNotNull { id -> allAnimeCategories.find { it.id.toString() == id } },
                itemLabel = { it.visualName },
                onDismissRequest = { showAnimeCategoriesDialog = false },
                onValueChanged = { newIncluded, newExcluded ->
                    animeAutoUpdateCategoriesPref.set(newIncluded.map { it.id.toString() }.toSet())
                    animeAutoUpdateCategoriesExcludePref.set(
                        newExcluded.map { it.id.toString() }
                            .toSet(),
                    )
                    showAnimeCategoriesDialog = false
                },
            )
        }

        val novelAutoUpdateCategoriesPref = libraryPreferences.novelUpdateCategories()
        val novelAutoUpdateCategoriesExcludePref = libraryPreferences.novelUpdateCategoriesExclude()

        val includedNovel by novelAutoUpdateCategoriesPref.collectAsStateWithLifecycle()
        val excludedNovel by novelAutoUpdateCategoriesExcludePref.collectAsStateWithLifecycle()
        var showNovelCategoriesDialog by rememberSaveable { mutableStateOf(false) }
        if (showNovelCategoriesDialog) {
            TriStateListDialog(
                title = stringResource(AYMR.strings.novel_categories),
                message = stringResource(AYMR.strings.pref_novel_library_update_categories_details),
                items = allNovelCategories,
                initialChecked = includedNovel.mapNotNull { id -> allNovelCategories.find { it.id.toString() == id } },
                initialInversed = excludedNovel.mapNotNull { id -> allNovelCategories.find { it.id.toString() == id } },
                itemLabel = { it.visualName },
                onDismissRequest = { showNovelCategoriesDialog = false },
                onValueChanged = { newIncluded, newExcluded ->
                    novelAutoUpdateCategoriesPref.set(newIncluded.map { it.id.toString() }.toSet())
                    novelAutoUpdateCategoriesExcludePref.set(
                        newExcluded.map { it.id.toString() }
                            .toSet(),
                    )
                    showNovelCategoriesDialog = false
                },
            )
        }

        val autoUpdateCategoriesPref = libraryPreferences.mangaUpdateCategories()
        val autoUpdateCategoriesExcludePref =
            libraryPreferences.mangaUpdateCategoriesExclude()

        val includedManga by autoUpdateCategoriesPref.collectAsStateWithLifecycle()
        val excludedManga by autoUpdateCategoriesExcludePref.collectAsStateWithLifecycle()
        var showMangaCategoriesDialog by rememberSaveable { mutableStateOf(false) }
        if (showMangaCategoriesDialog) {
            TriStateListDialog(
                title = stringResource(AYMR.strings.manga_categories),
                message = stringResource(AYMR.strings.pref_manga_library_update_categories_details),
                items = allMangaCategories,
                initialChecked = includedManga.mapNotNull { id -> allMangaCategories.find { it.id.toString() == id } },
                initialInversed = excludedManga.mapNotNull { id -> allMangaCategories.find { it.id.toString() == id } },
                itemLabel = { it.visualName },
                onDismissRequest = { showMangaCategoriesDialog = false },
                onValueChanged = { newIncluded, newExcluded ->
                    autoUpdateCategoriesPref.set(newIncluded.map { it.id.toString() }.toSet())
                    autoUpdateCategoriesExcludePref.set(
                        newExcluded.map { it.id.toString() }
                            .toSet(),
                    )
                    showMangaCategoriesDialog = false
                },
            )
        }

        customIntervalTarget?.let { target ->
            val currentHours = when (target) {
                UpdateIntervalTarget.GLOBAL -> autoUpdateInterval
                UpdateIntervalTarget.ANIME -> animeUpdateInterval
                UpdateIntervalTarget.MANGA -> mangaUpdateInterval
                UpdateIntervalTarget.NOVEL -> novelUpdateInterval
            }
            CustomUpdateIntervalDialog(
                initialHours = currentHours,
                onDismiss = { customIntervalTarget = null },
                onConfirm = { hours ->
                    when (target) {
                        UpdateIntervalTarget.GLOBAL -> {
                            autoUpdateIntervalPref.set(hours)
                            MangaLibraryUpdateJob.setupTask(context, hours)
                            AnimeLibraryUpdateJob.setupTask(context, hours)
                            NovelLibraryUpdateJob.setupTask(context, hours)
                        }
                        UpdateIntervalTarget.ANIME -> animeAutoUpdateIntervalPref.set(hours)
                        UpdateIntervalTarget.MANGA -> mangaAutoUpdateIntervalPref.set(hours)
                        UpdateIntervalTarget.NOVEL -> novelAutoUpdateIntervalPref.set(hours)
                    }
                    if (target != UpdateIntervalTarget.GLOBAL) {
                        ContextCompat.getMainExecutor(context).execute {
                            MangaLibraryUpdateJob.setupTask(context)
                        }
                    }
                    customIntervalTarget = null
                },
            )
        }

        val categoryIntervalEntries = persistentMapOf(
            -2 to stringResource(AYMR.strings.update_use_general),
            0 to stringResource(MR.strings.update_never),
            6 to stringResource(MR.strings.update_6hour),
            12 to stringResource(MR.strings.update_12hour),
            24 to stringResource(MR.strings.update_24hour),
            48 to stringResource(MR.strings.update_48hour),
            72 to stringResource(MR.strings.update_72hour),
            168 to stringResource(MR.strings.update_weekly),
            CUSTOM_UPDATE_INTERVAL_ENTRY to stringResource(MR.strings.update_interval_custom),
        )

        return listOf(
            Preference.PreferenceItem.ListPreference(
                preference = autoUpdateIntervalPref,
                entries = persistentMapOf(
                    0 to stringResource(MR.strings.update_never),
                    -1 to stringResource(MR.strings.update_on_app_start),
                    6 to stringResource(MR.strings.update_6hour),
                    12 to stringResource(MR.strings.update_12hour),
                    24 to stringResource(MR.strings.update_24hour),
                    48 to stringResource(MR.strings.update_48hour),
                    72 to stringResource(MR.strings.update_72hour),
                    168 to stringResource(MR.strings.update_weekly),
                    CUSTOM_UPDATE_INTERVAL_ENTRY to stringResource(MR.strings.update_interval_custom),
                ),
                title = stringResource(MR.strings.pref_library_update_interval),
                subtitleProvider = { value, entries ->
                    entries[value]
                        ?: customUpdateIntervalSubtitle(value, stringResource(MR.strings.update_every_hours))
                },
                onValueChanged = {
                    if (it == CUSTOM_UPDATE_INTERVAL_ENTRY) {
                        customIntervalTarget = UpdateIntervalTarget.GLOBAL
                        false
                    } else {
                        MangaLibraryUpdateJob.setupTask(context, it)
                        AnimeLibraryUpdateJob.setupTask(context, it)
                        NovelLibraryUpdateJob.setupTask(context, it)
                        true
                    }
                },
            ),
            Preference.PreferenceItem.ListPreference(
                preference = animeAutoUpdateIntervalPref,
                entries = categoryIntervalEntries,
                title = stringResource(AYMR.strings.pref_anime_library_update_interval_category),
                subtitleProvider = { value, entries ->
                    entries[value]
                        ?: customUpdateIntervalSubtitle(value, stringResource(MR.strings.update_every_hours))
                },
                onValueChanged = {
                    if (it == CUSTOM_UPDATE_INTERVAL_ENTRY) {
                        customIntervalTarget = UpdateIntervalTarget.ANIME
                        false
                    } else {
                        ContextCompat.getMainExecutor(context).execute {
                            MangaLibraryUpdateJob.setupTask(context)
                        }
                        true
                    }
                },
            ),
            Preference.PreferenceItem.ListPreference(
                preference = mangaAutoUpdateIntervalPref,
                entries = categoryIntervalEntries,
                title = stringResource(AYMR.strings.pref_manga_library_update_interval_category),
                subtitleProvider = { value, entries ->
                    entries[value]
                        ?: customUpdateIntervalSubtitle(value, stringResource(MR.strings.update_every_hours))
                },
                onValueChanged = {
                    if (it == CUSTOM_UPDATE_INTERVAL_ENTRY) {
                        customIntervalTarget = UpdateIntervalTarget.MANGA
                        false
                    } else {
                        ContextCompat.getMainExecutor(context).execute {
                            MangaLibraryUpdateJob.setupTask(context)
                        }
                        true
                    }
                },
            ),
            Preference.PreferenceItem.ListPreference(
                preference = novelAutoUpdateIntervalPref,
                entries = categoryIntervalEntries,
                title = stringResource(AYMR.strings.pref_novel_library_update_interval_category),
                subtitleProvider = { value, entries ->
                    entries[value]
                        ?: customUpdateIntervalSubtitle(value, stringResource(MR.strings.update_every_hours))
                },
                onValueChanged = {
                    if (it == CUSTOM_UPDATE_INTERVAL_ENTRY) {
                        customIntervalTarget = UpdateIntervalTarget.NOVEL
                        false
                    } else {
                        ContextCompat.getMainExecutor(context).execute {
                            MangaLibraryUpdateJob.setupTask(context)
                        }
                        true
                    }
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = autoUpdateWifiAndChargingOnlyPref,
                title = "${stringResource(MR.strings.connected_to_wifi)} + ${stringResource(MR.strings.charging)}",
                subtitle = stringResource(MR.strings.pref_library_update_restriction),
                enabled = autoUpdateInterval > 0,
                onValueChanged = { enabled ->
                    val currentRestrictions = autoUpdateDeviceRestrictionsPref.get()
                    val updatedRestrictions = if (enabled) {
                        currentRestrictions + setOf(DEVICE_ONLY_ON_WIFI, DEVICE_CHARGING)
                    } else {
                        currentRestrictions - setOf(DEVICE_ONLY_ON_WIFI, DEVICE_CHARGING)
                    }
                    autoUpdateDeviceRestrictionsPref.set(updatedRestrictions)
                    ContextCompat.getMainExecutor(context).execute {
                        MangaLibraryUpdateJob.setupTask(context)
                        AnimeLibraryUpdateJob.setupTask(context)
                        NovelLibraryUpdateJob.setupTask(context)
                    }
                    true
                },
            ),
            Preference.PreferenceItem.MultiSelectListPreference(
                preference = autoUpdateDeviceRestrictionsPref,
                entries = persistentMapOf(
                    DEVICE_ONLY_ON_WIFI to stringResource(MR.strings.connected_to_wifi),
                    DEVICE_NETWORK_NOT_METERED to stringResource(MR.strings.network_not_metered),
                    DEVICE_CHARGING to stringResource(MR.strings.charging),
                ),
                title = stringResource(MR.strings.pref_library_update_restriction),
                subtitle = stringResource(MR.strings.restrictions),
                enabled = autoUpdateInterval > 0 && !autoUpdateWifiAndChargingOnly,
                onValueChanged = {
                    // Post to event looper to allow the preference to be updated.
                    ContextCompat.getMainExecutor(context).execute {
                        MangaLibraryUpdateJob.setupTask(context)
                        AnimeLibraryUpdateJob.setupTask(context)
                        NovelLibraryUpdateJob.setupTask(context)
                    }
                    true
                },
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(AYMR.strings.anime_categories),
                subtitle = getCategoriesLabel(
                    allCategories = allAnimeCategories,
                    included = includedAnime,
                    excluded = excludedAnime,
                ),
                onClick = { showAnimeCategoriesDialog = true },
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(AYMR.strings.novel_categories),
                subtitle = getCategoriesLabel(
                    allCategories = allNovelCategories,
                    included = includedNovel,
                    excluded = excludedNovel,
                ),
                onClick = { showNovelCategoriesDialog = true },
            ),
            Preference.PreferenceItem.TextPreference(
                title = stringResource(AYMR.strings.manga_categories),
                subtitle = getCategoriesLabel(
                    allCategories = allMangaCategories,
                    included = includedManga,
                    excluded = excludedManga,
                ),
                onClick = { showMangaCategoriesDialog = true },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = libraryPreferences.autoUpdateMetadata(),
                title = stringResource(MR.strings.pref_library_update_refresh_metadata),
                subtitle = stringResource(MR.strings.pref_library_update_refresh_metadata_summary),
            ),
            Preference.PreferenceItem.MultiSelectListPreference(
                preference = libraryPreferences.autoUpdateItemRestrictions(),
                entries = persistentMapOf(
                    ENTRY_HAS_UNVIEWED to stringResource(AYMR.strings.pref_update_only_completely_read),
                    ENTRY_NON_VIEWED to stringResource(MR.strings.pref_update_only_started),
                    ENTRY_NON_COMPLETED to stringResource(MR.strings.pref_update_only_non_completed),
                    ENTRY_OUTSIDE_RELEASE_PERIOD to stringResource(MR.strings.pref_update_only_in_release_period),
                ),
                title = stringResource(MR.strings.pref_library_update_smart_update),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = libraryPreferences.newShowUpdatesCount(),
                title = stringResource(AYMR.strings.pref_library_update_show_tab_badge),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = libraryPreferences.animeGroupLibraryUpdateType(),
                entries = persistentMapOf(
                    tachiyomi.domain.library.model.GroupLibraryMode.GLOBAL to
                        stringResource(MR.strings.pref_group_library_update_type_global),
                    tachiyomi.domain.library.model.GroupLibraryMode.ALL_BUT_UNGROUPED to
                        stringResource(MR.strings.pref_group_library_update_type_all_but_ungrouped),
                    tachiyomi.domain.library.model.GroupLibraryMode.ALL to
                        stringResource(MR.strings.pref_group_library_update_type_all),
                ),
                title = "${stringResource(
                    MR.strings.pref_group_library_update_type,
                )} (${stringResource(AYMR.strings.label_anime)})",
                subtitle = stringResource(MR.strings.pref_group_library_update_type_summary),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = libraryPreferences.novelGroupLibraryUpdateType(),
                entries = persistentMapOf(
                    tachiyomi.domain.library.model.GroupLibraryMode.GLOBAL to
                        stringResource(MR.strings.pref_group_library_update_type_global),
                    tachiyomi.domain.library.model.GroupLibraryMode.ALL_BUT_UNGROUPED to
                        stringResource(MR.strings.pref_group_library_update_type_all_but_ungrouped),
                    tachiyomi.domain.library.model.GroupLibraryMode.ALL to
                        stringResource(MR.strings.pref_group_library_update_type_all),
                ),
                title = "${stringResource(
                    MR.strings.pref_group_library_update_type,
                )} (${stringResource(AYMR.strings.label_novel)})",
                subtitle = stringResource(MR.strings.pref_group_library_update_type_summary),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = libraryPreferences.mangaGroupLibraryUpdateType(),
                entries = persistentMapOf(
                    tachiyomi.domain.library.model.GroupLibraryMode.GLOBAL to
                        stringResource(MR.strings.pref_group_library_update_type_global),
                    tachiyomi.domain.library.model.GroupLibraryMode.ALL_BUT_UNGROUPED to
                        stringResource(MR.strings.pref_group_library_update_type_all_but_ungrouped),
                    tachiyomi.domain.library.model.GroupLibraryMode.ALL to
                        stringResource(MR.strings.pref_group_library_update_type_all),
                ),
                title = "${stringResource(
                    MR.strings.pref_group_library_update_type,
                )} (${stringResource(AYMR.strings.label_manga)})",
                subtitle = stringResource(MR.strings.pref_group_library_update_type_summary),
            ),
        )
    }

    @Composable
    private fun getPacingItem(): Preference.PreferenceItem.TextPreference {
        val navigator = LocalNavigator.currentOrThrow

        return Preference.PreferenceItem.TextPreference(
            title = stringResource(MR.strings.label_library_update_pacing),
            subtitle = stringResource(MR.strings.label_library_update_pacing_description),
            onClick = { navigator.push(LibraryUpdatePacingScreen) },
        )
    }

    @Composable
    private fun getRefreshCoversItem(): Preference.PreferenceItem.TextPreference {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        return Preference.PreferenceItem.TextPreference(
            title = stringResource(MR.strings.pref_refresh_library_covers),
            onClick = {
                // I15: library startNow is suspend (blocking WM guard) - off MAIN.
                scope.launch {
                    AnimeLibraryUpdateJob.startNow(context)
                    MangaLibraryUpdateJob.startNow(context)
                    NovelLibraryUpdateJob.startNow(context)
                }
                AnimeMetadataUpdateJob.startNow(context)
                MangaMetadataUpdateJob.startNow(context)
            },
        )
    }

    @Composable
    private fun getSeasonBehaviorGroup(
        libraryPreferences: LibraryPreferences,
    ): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_library_season),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = libraryPreferences.updateSeasonOnRefresh(),
                    title = stringResource(AYMR.strings.pref_update_seasons_refresh),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = libraryPreferences.updateSeasonOnLibraryUpdate(),
                    title = stringResource(AYMR.strings.pref_update_seasons_update),
                ),
            ),
        )
    }
}

internal fun List<NovelCategory>.toCategoryList(): List<Category> {
    return map {
        Category(
            id = it.id,
            name = it.name,
            order = it.order,
            flags = it.flags,
            hidden = it.hidden,
            hiddenFromHomeHub = false,
        )
    }
}
