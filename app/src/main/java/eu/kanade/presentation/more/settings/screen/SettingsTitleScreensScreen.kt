package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.UserProfilePreferences
import eu.kanade.domain.ui.model.AnimeMetadataSource
import eu.kanade.domain.ui.model.AuroraTitleHeroCtaMode
import eu.kanade.domain.ui.model.EpisodeListDensity
import eu.kanade.domain.ui.model.TitleScreenStyle
import eu.kanade.presentation.more.settings.Preference
import kotlinx.collections.immutable.toImmutableMap
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** The page of an anime, manga or novel. */
object SettingsTitleScreensScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.pref_category_title_screens

    @Composable
    override fun getPreferences(): List<Preference> {
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val userProfilePreferences = remember { Injekt.get<UserProfilePreferences>() }

        return listOf(
            Preference.PreferenceItem.ListPreference(
                preference = uiPreferences.titleScreenStyle(),
                entries = TitleScreenStyle.entries
                    .associateWith { stringResource(it.titleRes) }
                    .toImmutableMap(),
                title = stringResource(AYMR.strings.pref_title_screen_style),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.titleScreenAnimation(),
                title = stringResource(AYMR.strings.pref_title_screen_animation),
                subtitle = stringResource(AYMR.strings.pref_title_screen_animation_summary),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = userProfilePreferences.auroraTitleHeroCtaMode(),
                entries = resolveAuroraTitleHeroCtaModeOptions()
                    .associate { it.key to stringResource(it.titleRes) }
                    .toImmutableMap(),
                title = stringResource(AYMR.strings.pref_aurora_title_hero_cta_mode),
                subtitleProvider = { value, entries ->
                    stringResource(
                        AYMR.strings.pref_aurora_title_hero_cta_mode_summary,
                        entries[value].orEmpty(),
                    )
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.auroraFinishedStampEnabled(),
                title = stringResource(AYMR.strings.pref_aurora_finished_stamp),
                subtitle = stringResource(AYMR.strings.pref_aurora_finished_stamp_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.showOriginalTitle(),
                title = stringResource(AYMR.strings.pref_show_original_title),
                subtitle = stringResource(AYMR.strings.pref_show_original_title_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.showMangaScanlatorBranches(),
                title = stringResource(AYMR.strings.pref_show_manga_scanlator_branches),
                subtitle = stringResource(AYMR.strings.pref_show_manga_scanlator_branches_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.showSeasonTabs(),
                title = stringResource(AYMR.strings.pref_show_season_tabs),
                subtitle = stringResource(AYMR.strings.pref_show_season_tabs_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.alwaysShowFullEpisodeList(),
                title = stringResource(AYMR.strings.pref_always_show_full_episode_list),
                subtitle = stringResource(AYMR.strings.pref_always_show_full_episode_list_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.alwaysShowFullChapterListManga(),
                title = stringResource(AYMR.strings.pref_always_show_full_chapter_list_manga),
                subtitle = stringResource(AYMR.strings.pref_always_show_full_chapter_list_manga_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = uiPreferences.alwaysShowFullChapterListNovel(),
                title = stringResource(AYMR.strings.pref_always_show_full_chapter_list_novel),
                subtitle = stringResource(AYMR.strings.pref_always_show_full_chapter_list_novel_summary),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = uiPreferences.episodeListDensity(),
                entries = EpisodeListDensity.entries
                    .associateWith { stringResource(it.titleRes) }
                    .toImmutableMap(),
                title = stringResource(AYMR.strings.pref_episode_list_density),
                subtitle = stringResource(AYMR.strings.pref_episode_list_density_summary),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = uiPreferences.metadataSource(),
                entries = AnimeMetadataSource.entries
                    .associateWith {
                        when (it) {
                            AnimeMetadataSource.ANILIST -> "Anilist"
                            AnimeMetadataSource.SHIKIMORI -> "Shikimori"
                            AnimeMetadataSource.NONE -> stringResource(MR.strings.off)
                        }
                    }
                    .toImmutableMap(),
                title = stringResource(AYMR.strings.pref_anime_metadata_source),
                subtitle = stringResource(AYMR.strings.pref_anime_metadata_source_summary),
            ),
        )
    }
}

internal fun resolveAuroraTitleHeroCtaModeOptions(): List<AuroraTitleHeroCtaMode> {
    return listOf(
        AuroraTitleHeroCtaMode.Aurora,
        AuroraTitleHeroCtaMode.Classic,
    )
}
