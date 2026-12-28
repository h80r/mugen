package eu.kanade.presentation.more.settings.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GetApp
import androidx.compose.material.icons.outlined.ImportExport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Recommend
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.more.settings.screen.about.AboutScreen
import eu.kanade.presentation.more.settings.screen.player.SettingsVideoScreen
import eu.kanade.tachiyomi.ui.category.CategoriesTab
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

internal data class SettingsNavigationItem(
    val key: String,
    val titleRes: StringResource,
    val subtitleRes: StringResource? = null,
    val subtitleType: SettingsSubtitleType = SettingsSubtitleType.Resource,
    val icon: ImageVector,
    val screen: VoyagerScreen,
)

internal enum class SettingsSubtitleType {
    Resource,
    AppVersion,
}

@Composable
internal fun SettingsNavigationItem.subtitleText(): String? {
    return when (subtitleType) {
        SettingsSubtitleType.Resource -> subtitleRes?.let { stringResource(it) }
        SettingsSubtitleType.AppVersion -> {
            "${stringResource(MR.strings.app_name)} ${AboutScreen.getVersionName(withBuildDate = false)}"
        }
    }
}

/** The cards of the Settings root. Each lists its screens, which are the only way in from Settings. */
internal enum class SettingsCard(
    val titleRes: StringResource,
    val icon: ImageVector,
    val items: List<SettingsNavigationItem>,
) {
    ReadAndWatch(
        AYMR.strings.settings_card_read_and_watch,
        Icons.AutoMirrored.Outlined.ChromeReaderMode,
        readAndWatchItems(),
    ),
    Library(MR.strings.pref_category_library, Icons.Outlined.CollectionsBookmark, libraryItems()),
    Appearance(MR.strings.pref_category_appearance, Icons.Outlined.Palette, appearanceItems()),
    SourcesAndAccounts(
        AYMR.strings.settings_card_sources_and_accounts,
        Icons.Outlined.Dns,
        sourcesAndAccountsItems(),
    ),
    Data(AYMR.strings.settings_card_data, Icons.Outlined.Storage, dataItems()),
    App(AYMR.strings.settings_card_app, Icons.Outlined.Tune, appItems()),
    ;

    companion object {
        /** The card that lists [screen], or null for screens that are not on a card, such as the search. */
        fun of(screen: VoyagerScreen): SettingsCard? = entries.find { card -> card.items.any { it.opens(screen) } }
    }
}

internal fun SettingsNavigationItem.opens(other: VoyagerScreen): Boolean {
    val target = if (other is SettingsPartScreen) other.whole else other
    return screen::class == target::class
}

private fun readAndWatchItems(): List<SettingsNavigationItem> = listOf(
    SettingsNavigationItem(
        key = "reading_manga",
        titleRes = AYMR.strings.label_manga,
        subtitleRes = MR.strings.pref_reader_summary,
        icon = Icons.AutoMirrored.Outlined.ChromeReaderMode,
        screen = SettingsReaderScreen,
    ),
    SettingsNavigationItem(
        key = "reading_novel",
        titleRes = AYMR.strings.label_novel,
        subtitleRes = AYMR.strings.pref_novel_reader_summary,
        icon = Icons.Outlined.Book,
        screen = SettingsNovelReaderScreen,
    ),
    SettingsNavigationItem(
        key = "reading_video",
        titleRes = AYMR.strings.label_video_reading,
        subtitleRes = AYMR.strings.pref_player_settings_summary,
        icon = Icons.Outlined.VideoSettings,
        screen = SettingsVideoScreen,
    ),
    SettingsNavigationItem(
        key = "translation",
        titleRes = AYMR.strings.settings_translation_and_dictionary,
        subtitleRes = AYMR.strings.settings_translation_and_dictionary_summary,
        icon = Icons.Outlined.Translate,
        screen = SettingsTranslationScreen,
    ),
)

private fun libraryItems(): List<SettingsNavigationItem> = listOf(
    SettingsNavigationItem(
        key = "categories",
        titleRes = AYMR.strings.general_categories,
        subtitleRes = AYMR.strings.settings_categories_summary,
        icon = Icons.AutoMirrored.Outlined.Label,
        screen = CategoriesTab,
    ),
    SettingsNavigationItem(
        key = "content",
        titleRes = AYMR.strings.settings_content,
        subtitleRes = AYMR.strings.settings_content_summary,
        icon = Icons.Outlined.CollectionsBookmark,
        screen = SettingsContentScreen,
    ),
    SettingsNavigationItem(
        key = "library_update",
        titleRes = AYMR.strings.settings_automatic_update,
        subtitleRes = AYMR.strings.settings_automatic_update_summary,
        icon = Icons.Outlined.Update,
        screen = SettingsLibraryUpdateScreen,
    ),
    SettingsNavigationItem(
        key = "downloads",
        titleRes = MR.strings.pref_category_downloads,
        subtitleRes = MR.strings.pref_downloads_summary,
        icon = Icons.Outlined.GetApp,
        screen = SettingsDownloadScreen,
    ),
    SettingsNavigationItem(
        key = "suggestions",
        titleRes = MR.strings.pref_entry_suggestions,
        subtitleRes = AYMR.strings.settings_suggestions_summary,
        icon = Icons.Outlined.Recommend,
        screen = SettingsDiscoveryScreen,
    ),
)

private fun appearanceItems(): List<SettingsNavigationItem> = listOf(
    SettingsNavigationItem(
        key = "theme",
        titleRes = AYMR.strings.settings_theme_and_fonts,
        subtitleRes = AYMR.strings.settings_theme_and_fonts_summary,
        icon = Icons.Outlined.Palette,
        screen = SettingsThemeScreen,
    ),
    SettingsNavigationItem(
        key = "bar_and_explore",
        titleRes = AYMR.strings.settings_bar_and_explore,
        subtitleRes = AYMR.strings.settings_bar_and_explore_summary,
        icon = Icons.Outlined.Explore,
        screen = SettingsExploreScreen,
    ),
    SettingsNavigationItem(
        key = "title_screens",
        titleRes = AYMR.strings.pref_category_title_screens,
        subtitleRes = AYMR.strings.settings_title_screens_summary,
        icon = Icons.AutoMirrored.Outlined.Article,
        screen = SettingsTitleScreensScreen,
    ),
    SettingsNavigationItem(
        key = "cosmetics",
        titleRes = AYMR.strings.pref_cosmetics_title,
        subtitleRes = AYMR.strings.settings_cosmetics_summary,
        icon = Icons.Outlined.AutoAwesome,
        screen = SettingsCosmeticsScreen,
    ),
)

private fun sourcesAndAccountsItems(): List<SettingsNavigationItem> = listOf(
    SettingsNavigationItem(
        key = "sources",
        titleRes = AYMR.strings.settings_sources_and_extensions,
        subtitleRes = MR.strings.pref_browse_summary,
        icon = Icons.Outlined.Dns,
        screen = SettingsBrowseScreen,
    ),
    SettingsNavigationItem(
        key = "tracking",
        titleRes = MR.strings.pref_category_tracking,
        subtitleRes = MR.strings.pref_tracking_summary,
        icon = Icons.Outlined.Sync,
        screen = SettingsTrackingScreen,
    ),
)

private fun dataItems(): List<SettingsNavigationItem> = listOf(
    SettingsNavigationItem(
        key = "backup",
        titleRes = AYMR.strings.settings_backup_and_cloud,
        subtitleRes = AYMR.strings.settings_backup_and_cloud_summary,
        icon = Icons.Outlined.CloudUpload,
        screen = SettingsBackupScreen,
    ),
    SettingsNavigationItem(
        key = "storage",
        titleRes = AYMR.strings.label_storage,
        subtitleRes = AYMR.strings.settings_storage_summary,
        icon = Icons.Outlined.Storage,
        screen = SettingsStorageScreen,
    ),
    SettingsNavigationItem(
        key = "import_export",
        titleRes = AYMR.strings.settings_import_and_export,
        subtitleRes = AYMR.strings.settings_import_and_export_summary,
        icon = Icons.Outlined.ImportExport,
        screen = SettingsImportExportScreen,
    ),
)

private fun appItems(): List<SettingsNavigationItem> = listOf(
    SettingsNavigationItem(
        key = "general",
        titleRes = AYMR.strings.settings_language_and_general,
        subtitleRes = AYMR.strings.settings_language_and_general_summary,
        icon = Icons.Outlined.Language,
        screen = SettingsGeneralScreen,
    ),
    SettingsNavigationItem(
        key = "security",
        titleRes = MR.strings.pref_category_security,
        subtitleRes = MR.strings.pref_security_summary,
        icon = Icons.Outlined.Security,
        screen = SettingsSecurityScreen,
    ),
    SettingsNavigationItem(
        key = "advanced",
        titleRes = MR.strings.pref_category_advanced,
        subtitleRes = MR.strings.pref_advanced_summary,
        icon = Icons.Outlined.Code,
        screen = SettingsAdvancedScreen,
    ),
    SettingsNavigationItem(
        key = "about",
        titleRes = AYMR.strings.settings_about_and_help,
        subtitleType = SettingsSubtitleType.AppVersion,
        icon = Icons.Outlined.Info,
        screen = AboutScreen,
    ),
)
