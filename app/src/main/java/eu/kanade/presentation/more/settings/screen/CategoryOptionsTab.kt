package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.util.fastMap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import eu.kanade.presentation.category.visualName
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.PreferenceItem
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.launch
import tachiyomi.domain.category.anime.interactor.GetAnimeCategories
import tachiyomi.domain.category.manga.interactor.GetMangaCategories
import tachiyomi.domain.category.manga.interactor.ResetMangaCategoryFlags
import tachiyomi.domain.category.novel.interactor.GetNovelCategories
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsStateWithLifecycle
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** The last tab of the Categories screen. */
internal object CategoryOptionsTab : SettingsTab {

    override val titleRes get() = AYMR.strings.settings_tab_options

    @Composable
    override fun getPreferences(): List<Preference> {
        val allCategories by remember { Injekt.get<GetMangaCategories>() }
            .subscribe().collectAsStateWithLifecycle(initialValue = emptyList())
        val allAnimeCategories by remember { Injekt.get<GetAnimeCategories>() }
            .subscribe().collectAsStateWithLifecycle(initialValue = emptyList())
        val novelCategories by remember { Injekt.get<GetNovelCategories>() }
            .subscribe().collectAsStateWithLifecycle(initialValue = emptyList())
        val allNovelCategories = novelCategories.toCategoryList()
        val libraryPreferences = remember { Injekt.get<LibraryPreferences>() }
        val scope = rememberCoroutineScope()

        // For default category
        val mangaIds = listOf(libraryPreferences.defaultMangaCategory().defaultValue()) +
            allCategories.fastMap { it.id.toInt() }
        val animeIds = listOf(libraryPreferences.defaultAnimeCategory().defaultValue()) +
            allAnimeCategories.fastMap { it.id.toInt() }
        val novelIds = listOf(libraryPreferences.defaultNovelCategory().defaultValue()) +
            allNovelCategories.fastMap { it.id.toInt() }

        val mangaLabels = listOf(stringResource(MR.strings.default_category_summary)) +
            allCategories.fastMap { it.visualName }
        val animeLabels = listOf(stringResource(MR.strings.default_category_summary)) +
            allAnimeCategories.fastMap { it.visualName }
        val novelLabels = listOf(stringResource(MR.strings.default_category_summary)) +
            allNovelCategories.fastMap { it.visualName }

        return listOf(
            Preference.PreferenceItem.ListPreference(
                preference = libraryPreferences.defaultAnimeCategory(),
                entries = animeIds.zip(animeLabels).toMap().toImmutableMap(),
                title = stringResource(AYMR.strings.default_anime_category),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = libraryPreferences.defaultNovelCategory(),
                entries = novelIds.zip(novelLabels).toMap().toImmutableMap(),
                title = stringResource(AYMR.strings.default_novel_category),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = libraryPreferences.defaultMangaCategory(),
                entries = mangaIds.zip(mangaLabels).toMap().toImmutableMap(),
                title = stringResource(AYMR.strings.default_manga_category),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = libraryPreferences.categorizedDisplaySettings(),
                title = stringResource(MR.strings.categorized_display_settings),
                onValueChanged = {
                    if (!it) {
                        scope.launch {
                            Injekt.get<ResetMangaCategoryFlags>().await()
                        }
                    }
                    true
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = libraryPreferences.hideHiddenCategoriesSettings(),
                title = stringResource(AYMR.strings.pref_category_hide_hidden),
            ),
        )
    }
}
