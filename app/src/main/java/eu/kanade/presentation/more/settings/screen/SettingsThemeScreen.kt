package eu.kanade.presentation.more.settings.screen

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.EInkProfile
import eu.kanade.domain.ui.model.ThemeMode
import eu.kanade.domain.ui.model.setAppCompatDelegateThemeMode
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.widget.AppThemeModePreferenceWidget
import eu.kanade.presentation.more.settings.widget.AppThemePreferenceWidget
import eu.kanade.presentation.more.settings.widget.ListPreferenceWidget
import eu.kanade.presentation.reader.novel.NovelReaderFontOption
import eu.kanade.presentation.reader.novel.NovelReaderFontSource
import eu.kanade.presentation.reader.novel.buildNovelReaderFontCatalog
import eu.kanade.presentation.reader.novel.importNovelReaderCustomFont
import eu.kanade.presentation.reader.novel.removeNovelReaderCustomFont
import eu.kanade.presentation.theme.rememberAppFontFamily
import eu.kanade.tachiyomi.ui.reader.novel.setting.NovelReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.toPersistentList
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** The look of the whole app: theme, colors and fonts. */
object SettingsThemeScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.settings_theme_and_fonts

    @Composable
    override fun getPreferences(): List<Preference> {
        val uiPreferences = remember { Injekt.get<UiPreferences>() }

        return listOf(
            getThemeGroup(uiPreferences = uiPreferences),
            getFontsGroup(uiPreferences = uiPreferences),
        )
    }

    @Composable
    private fun getThemeGroup(
        uiPreferences: UiPreferences,
    ): Preference.PreferenceGroup {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow

        val themeModePref = uiPreferences.themeMode()
        val themeMode by themeModePref.collectAsState()

        val appThemePref = uiPreferences.appTheme()
        val appTheme by appThemePref.collectAsState()

        val amoledPref = uiPreferences.themeDarkAmoled()
        val amoled by amoledPref.collectAsState()

        val eInkProfilePref = uiPreferences.eInkProfile()
        val eInkProfile by eInkProfilePref.collectAsState()

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_category_theme),
            preferenceItems = buildList<Preference.PreferenceItem<out Any>> {
                add(
                    Preference.PreferenceItem.CustomPreference(
                        title = stringResource(MR.strings.pref_app_theme),
                    ) {
                        Column {
                            AppThemeModePreferenceWidget(
                                value = themeMode,
                                onItemClick = {
                                    themeModePref.set(it)
                                    setAppCompatDelegateThemeMode(it)
                                },
                            )

                            AppThemePreferenceWidget(
                                value = appTheme,
                                amoled = amoled,
                                onItemClick = {
                                    appThemePref.set(it)
                                },
                            )
                        }
                    },
                )
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = amoledPref,
                        title = stringResource(MR.strings.pref_dark_theme_pure_black),
                        enabled = themeMode != ThemeMode.LIGHT,
                        onValueChanged = {
                            (context as? Activity)?.let { ActivityCompat.recreate(it) }
                            true
                        },
                    ),
                )
                add(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(AYMR.strings.pref_e_ink_profile),
                        subtitle = stringResource(eInkProfile.titleRes),
                        onClick = { navigator.push(SettingsEInkScreen) },
                    ),
                )
                if (!eInkProfile.isEnabled) {
                    add(
                        Preference.PreferenceItem.SwitchPreference(
                            preference = uiPreferences.animatedAuroraBackground(),
                            title = stringResource(AYMR.strings.pref_animated_aurora_background),
                            subtitle = stringResource(AYMR.strings.pref_animated_aurora_background_summary),
                        ),
                    )
                    add(
                        Preference.PreferenceItem.SwitchPreference(
                            preference = uiPreferences.auroraDarkRimLightEnabled(),
                            title = stringResource(AYMR.strings.pref_aurora_dark_rim_light),
                            subtitle = stringResource(AYMR.strings.pref_aurora_dark_rim_light_summary),
                        ),
                    )
                }
            }.toPersistentList(),
        )
    }

    @Composable
    private fun getFontsGroup(
        uiPreferences: UiPreferences,
    ): Preference.PreferenceGroup {
        val context = LocalContext.current

        val appUiFontPref = uiPreferences.appUiFontId()
        val coverTitleFontPref = uiPreferences.coverTitleFontId()
        val appUiFontId by appUiFontPref.collectAsState()
        val coverTitleFontId by coverTitleFontPref.collectAsState()
        val canResetAppearanceFonts = shouldEnableAppearanceFontsReset(
            appUiFontId = appUiFontId,
            coverTitleFontId = coverTitleFontId,
        )
        var fontCatalogVersion by rememberSaveable { mutableIntStateOf(0) }
        val fontCatalog = remember(context, fontCatalogVersion) {
            buildNovelReaderFontCatalog(context)
        }
        val importedFonts = remember(fontCatalog) {
            fontCatalog.filter { it.source == NovelReaderFontSource.USER_IMPORTED }
        }
        val importFontLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            val importedFont = importNovelReaderCustomFont(context, uri).getOrNull()
            if (importedFont == null) {
                context.toast(AYMR.strings.novel_reader_font_import_failed)
                return@rememberLauncherForActivityResult
            }
            fontCatalogVersion += 1
        }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_fonts_settings),
            preferenceItems = buildList<Preference.PreferenceItem<out Any>> {
                add(
                    Preference.PreferenceItem.CustomPreference(
                        title = stringResource(AYMR.strings.pref_app_font_family),
                    ) {
                        FontListPreferenceWidget(
                            title = stringResource(AYMR.strings.pref_app_font_family),
                            value = appUiFontId,
                            fontCatalog = fontCatalog,
                            onValueChange = { appUiFontPref.set(it) },
                        )
                    },
                )
                add(
                    Preference.PreferenceItem.CustomPreference(
                        title = stringResource(AYMR.strings.pref_cover_title_font_family),
                    ) {
                        FontListPreferenceWidget(
                            title = stringResource(AYMR.strings.pref_cover_title_font_family),
                            value = coverTitleFontId,
                            fontCatalog = fontCatalog,
                            onValueChange = { coverTitleFontPref.set(it) },
                        )
                    },
                )
                add(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(AYMR.strings.pref_font_reset_defaults),
                        subtitle = stringResource(AYMR.strings.pref_font_reset_defaults_summary),
                        enabled = canResetAppearanceFonts,
                        onClick = {
                            appUiFontPref.set(UiPreferences.DEFAULT_APP_UI_FONT_ID)
                            coverTitleFontPref.set(UiPreferences.DEFAULT_COVER_TITLE_FONT_ID)
                        },
                    ),
                )
                add(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(AYMR.strings.pref_font_import),
                        subtitle = stringResource(AYMR.strings.pref_font_import_summary),
                        onClick = {
                            importFontLauncher.launch(arrayOf("*/*"))
                        },
                    ),
                )
                if (importedFonts.isEmpty()) {
                    add(
                        Preference.PreferenceItem.InfoPreference(
                            title = stringResource(AYMR.strings.novel_reader_font_section_empty_imported),
                        ),
                    )
                } else {
                    importedFonts.forEach { font ->
                        add(
                            Preference.PreferenceItem.TextPreference(
                                title = stringResource(AYMR.strings.pref_font_remove_named, font.label),
                                onClick = {
                                    if (removeNovelReaderCustomFont(font.filePath).isSuccess) {
                                        if (appUiFontId == font.id) {
                                            appUiFontPref.set(UiPreferences.DEFAULT_APP_UI_FONT_ID)
                                        }
                                        if (coverTitleFontId == font.id) {
                                            coverTitleFontPref.set(UiPreferences.DEFAULT_COVER_TITLE_FONT_ID)
                                        }
                                        fontCatalogVersion += 1
                                    }
                                },
                            ),
                        )
                    }
                }
            }.toPersistentList(),
        )
    }
}

@Composable
private fun FontListPreferenceWidget(
    title: String,
    value: String,
    fontCatalog: List<NovelReaderFontOption>,
    onValueChange: (String) -> Unit,
) {
    val fallbackLabel = stringResource(MR.strings.label_default)
    val entries = remember(fontCatalog, fallbackLabel) {
        fontCatalog.associate { font ->
            font.id to if (font.label.isBlank()) fallbackLabel else font.label
        }
    }
    val subtitle = remember(value, fontCatalog, fallbackLabel) {
        fontCatalog.firstOrNull { it.id == value }?.label
            ?.takeIf { it.isNotBlank() }
            ?: fallbackLabel
    }

    ListPreferenceWidget(
        value = value,
        title = title,
        subtitle = subtitle,
        icon = null,
        entries = entries,
        entryTextStyle = { fontId ->
            val fontOption = fontCatalog.firstOrNull { it.id == fontId }
            if (fontOption == null) {
                null
            } else {
                val fontFamily = rememberAppFontFamily(fontOption)
                MaterialTheme.typography.bodyLarge.copy(fontFamily = fontFamily)
            }
        },
        onValueChange = onValueChange,
    )
}

internal fun shouldEnableAppearanceFontsReset(
    appUiFontId: String,
    coverTitleFontId: String,
): Boolean {
    return appUiFontId != UiPreferences.DEFAULT_APP_UI_FONT_ID ||
        coverTitleFontId != UiPreferences.DEFAULT_COVER_TITLE_FONT_ID
}

internal fun seedEInkAutoOptimizationDefaults(
    eInkProfile: EInkProfile,
    readerPreferences: ReaderPreferences,
    novelReaderPreferences: NovelReaderPreferences,
) {
    readerPreferences.pageTransitions().set(false)
    readerPreferences.flashOnPageChange().set(true)
    readerPreferences.grayscale().set(eInkProfile == EInkProfile.MONOCHROME)
    readerPreferences.invertedColors().set(false)
    readerPreferences.keepScreenOn().set(true)

    novelReaderPreferences.fullScreenMode().set(true)
    novelReaderPreferences.keepScreenOn().set(true)
}
