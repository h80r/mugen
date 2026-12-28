package eu.kanade.presentation.more.settings.screen

import android.os.Build
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import eu.kanade.domain.base.BasePreferences
import eu.kanade.domain.source.service.SourcePreferences
import eu.kanade.domain.source.service.SourcePreferences.DataSaver
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.widget.BasePreferenceWidget
import eu.kanade.presentation.reader.settings.ReaderTapZonesEditor
import eu.kanade.tachiyomi.data.cache.ChapterCache
import eu.kanade.tachiyomi.ui.reader.setting.ReaderOrientation
import eu.kanade.tachiyomi.ui.reader.setting.ReaderPreferences
import eu.kanade.tachiyomi.ui.reader.setting.ReadingMode
import eu.kanade.tachiyomi.util.system.GLUtil
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentMap
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.lang.launchNonCancellable
import tachiyomi.core.common.util.lang.withUIContext
import tachiyomi.core.common.util.system.ImageUtil
import tachiyomi.domain.entries.manga.interactor.ResetMangaViewerFlags
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.text.NumberFormat

object SettingsReaderScreen : TabbedSettings {

    override val titleRes get() = AYMR.strings.label_manga

    override fun tabs() = listOf(
        SettingsTab(MR.strings.pref_category_reading) { getReadingPreferences(readerPreferences()) },
        SettingsTab(AYMR.strings.settings_tab_paged) { getPagedPreferences(readerPreferences()) },
        SettingsTab(MR.strings.webtoon_viewer) { getWebtoonPreferences(readerPreferences()) },
        SettingsTab(AYMR.strings.settings_tab_performance) {
            listOf(getPerformanceGroup(readerPreferences()), getDataSaverGroup())
        },
    )

    @Composable
    private fun readerPreferences(): ReaderPreferences = remember { Injekt.get<ReaderPreferences>() }

    @Composable
    private fun getReadingPreferences(readerPref: ReaderPreferences): List<Preference> {
        return listOf(
            Preference.PreferenceItem.ListPreference(
                preference = readerPref.defaultReadingMode(),
                entries = ReadingMode.entries.drop(1)
                    .associate { it.flagValue to stringResource(it.stringRes) }
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_viewer_type),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPref.useAutoWebtoon(),
                title = stringResource(MR.strings.pref_auto_webtoon_mode),
                subtitle = stringResource(MR.strings.pref_auto_webtoon_mode_summary),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = readerPref.doubleTapAnimSpeed(),
                entries = persistentMapOf(
                    1 to stringResource(MR.strings.double_tap_anim_speed_0),
                    500 to stringResource(MR.strings.double_tap_anim_speed_normal),
                    250 to stringResource(MR.strings.double_tap_anim_speed_fast),
                ),
                title = stringResource(MR.strings.pref_double_tap_anim_speed),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPref.showReadingMode(),
                title = stringResource(MR.strings.pref_show_reading_mode),
                subtitle = stringResource(MR.strings.pref_show_reading_mode_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPref.showNavigationOverlayOnStart(),
                title = stringResource(MR.strings.pref_show_navigation_mode),
                subtitle = stringResource(MR.strings.pref_show_navigation_mode_summary),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPref.pageTransitions(),
                title = stringResource(MR.strings.pref_page_transitions),
            ),
            getDisplayGroup(readerPreferences = readerPref),
            getReadingGroup(readerPreferences = readerPref),
            getNavigationGroup(readerPreferences = readerPref),
            getActionsGroup(readerPreferences = readerPref),
        )
    }

    @Composable
    private fun getDisplayGroup(readerPreferences: ReaderPreferences): Preference.PreferenceGroup {
        val fullscreenPref = readerPreferences.fullscreen()
        val fullscreen by fullscreenPref.collectAsState()
        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_category_display),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.defaultOrientationType(),
                    entries = ReaderOrientation.entries.drop(1)
                        .associate { it.flagValue to stringResource(it.stringRes) }
                        .toImmutableMap(),
                    title = stringResource(MR.strings.pref_rotation_type),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.readerTheme(),
                    entries = persistentMapOf(
                        1 to stringResource(MR.strings.black_background),
                        2 to stringResource(MR.strings.gray_background),
                        0 to stringResource(MR.strings.white_background),
                        3 to stringResource(MR.strings.automatic_background),
                    ),
                    title = stringResource(MR.strings.pref_reader_theme),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = fullscreenPref,
                    title = stringResource(MR.strings.pref_fullscreen),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.cutoutShort(),
                    title = stringResource(MR.strings.pref_cutout_short),
                    enabled = fullscreen &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                        LocalView.current.rootWindowInsets?.displayCutout != null, // has cutout
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.keepScreenOn(),
                    title = stringResource(MR.strings.pref_keep_screen_on),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.showPageNumber(),
                    title = stringResource(MR.strings.pref_show_page_number),
                ),
            ),
        )
    }

    @Composable
    private fun getReadingGroup(readerPreferences: ReaderPreferences): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_category_reading),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.skipRead(),
                    title = stringResource(MR.strings.pref_skip_read_chapters),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.skipFiltered(),
                    title = stringResource(MR.strings.pref_skip_filtered_chapters),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.skipDupe(),
                    title = stringResource(MR.strings.pref_skip_dupe_chapters),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.alwaysShowChapterTransition(),
                    title = stringResource(MR.strings.pref_always_show_chapter_transition),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.showFinaleCard(),
                    title = stringResource(MR.strings.pref_reader_finale_card),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.preserveReadingPosition(),
                    title = stringResource(AYMR.strings.pref_preserve_reading_position),
                ),
            ),
        )
    }

    @Composable
    private fun getPerformanceGroup(readerPreferences: ReaderPreferences): Preference.PreferenceGroup {
        val preloadEntries = (ReaderPreferences.PRELOAD_PAGES_MIN..ReaderPreferences.PRELOAD_PAGES_MAX)
            .associateWith { it.toString() }
            .toImmutableMap()
        val cacheEntries = persistentMapOf(
            50 to stringResource(MR.strings.pref_reader_image_cache_size_50_mb),
            100 to stringResource(MR.strings.pref_reader_image_cache_size_100_mb),
            250 to stringResource(MR.strings.pref_reader_image_cache_size_250_mb),
            500 to stringResource(MR.strings.pref_reader_image_cache_size_500_mb),
            1024 to stringResource(MR.strings.pref_reader_image_cache_size_1_gb),
        )
        val chapterCache = remember { Injekt.get<ChapterCache>() }

        val basePreferences = remember { Injekt.get<BasePreferences>() }

        val adaptivePreloadPref = readerPreferences.adaptivePreload()
        val adaptivePreload by adaptivePreloadPref.collectAsState()

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_reader_performance_cache),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.preloadPagesBefore(),
                    entries = preloadEntries,
                    title = stringResource(MR.strings.pref_reader_preload_pages_before),
                    subtitle = stringResource(MR.strings.pref_reader_preload_pages_before_summary),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.preloadPagesAfter(),
                    entries = preloadEntries,
                    title = stringResource(MR.strings.pref_reader_preload_pages_after),
                    subtitle = stringResource(MR.strings.pref_reader_preload_pages_after_summary),
                    enabled = !adaptivePreload,
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.preloadNextChapter(),
                    title = stringResource(MR.strings.pref_reader_preload_next_chapter),
                    subtitle = stringResource(MR.strings.pref_reader_preload_next_chapter_summary),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = adaptivePreloadPref,
                    title = stringResource(MR.strings.pref_adaptive_preload),
                    subtitle = stringResource(MR.strings.pref_adaptive_preload_summary),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.imageCacheSizeMb(),
                    entries = cacheEntries,
                    title = stringResource(MR.strings.pref_reader_image_cache_size),
                    subtitle = stringResource(MR.strings.pref_reader_image_cache_size_summary),
                    onValueChanged = {
                        chapterCache.setMaxSizeMb(it)
                        true
                    },
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.hardwareTilesEnabled(),
                    title = stringResource(AYMR.strings.pref_reader_hardware_tiles),
                    subtitle = stringResource(AYMR.strings.pref_reader_hardware_tiles_summary),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.rgb565ForGrayscale(),
                    title = stringResource(AYMR.strings.pref_reader_rgb565_tiles),
                    subtitle = stringResource(AYMR.strings.pref_reader_rgb565_tiles_summary),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.pauseShadersOnFling(),
                    title = stringResource(AYMR.strings.pref_reader_pause_shaders_on_fling),
                    subtitle = stringResource(AYMR.strings.pref_reader_pause_shaders_on_fling_summary),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.decoderThreadCount(),
                    entries = persistentMapOf(
                        0 to stringResource(AYMR.strings.pref_reader_decoder_threads_auto),
                        2 to stringResource(AYMR.strings.pref_reader_decoder_threads_count, 2),
                        4 to stringResource(AYMR.strings.pref_reader_decoder_threads_count, 4),
                        6 to stringResource(AYMR.strings.pref_reader_decoder_threads_count, 6),
                    ),
                    title = stringResource(AYMR.strings.pref_reader_decoder_threads),
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = basePreferences.hardwareBitmapThreshold(),
                    entries = GLUtil.CUSTOM_TEXTURE_LIMIT_OPTIONS
                        .mapIndexed { index, option ->
                            val display = if (index == 0) {
                                stringResource(MR.strings.pref_hardware_bitmap_threshold_default, option)
                            } else {
                                option.toString()
                            }
                            option to display
                        }
                        .toMap()
                        .toImmutableMap(),
                    title = stringResource(MR.strings.pref_hardware_bitmap_threshold),
                    subtitleProvider = { value, options ->
                        stringResource(MR.strings.pref_hardware_bitmap_threshold_summary, options[value].orEmpty())
                    },
                    enabled = !ImageUtil.HARDWARE_BITMAP_UNSUPPORTED &&
                        GLUtil.DEVICE_TEXTURE_LIMIT > GLUtil.SAFE_TEXTURE_LIMIT,
                ),
            ),
        )
    }

    // SY -->
    @Composable
    private fun getDataSaverGroup(): Preference.PreferenceGroup {
        val sourcePreferences = remember { Injekt.get<SourcePreferences>() }
        val dataSaver by sourcePreferences.dataSaver().collectAsState()
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.data_saver),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = sourcePreferences.dataSaver(),
                    entries = persistentMapOf(
                        DataSaver.NONE to stringResource(MR.strings.disabled),
                        DataSaver.BANDWIDTH_HERO to stringResource(AYMR.strings.bandwidth_hero),
                        DataSaver.WSRV_NL to stringResource(AYMR.strings.wsrv),
                        DataSaver.RESMUSH_IT to stringResource(AYMR.strings.resmush),
                    ),
                    title = stringResource(AYMR.strings.data_saver),
                    subtitle = stringResource(AYMR.strings.data_saver_summary),
                ),
                Preference.PreferenceItem.EditTextPreference(
                    preference = sourcePreferences.dataSaverServer(),
                    title = stringResource(AYMR.strings.bandwidth_data_saver_server),
                    subtitle = stringResource(AYMR.strings.data_saver_server_summary),
                    enabled = dataSaver == DataSaver.BANDWIDTH_HERO,
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = sourcePreferences.dataSaverDownloader(),
                    title = stringResource(AYMR.strings.data_saver_downloader),
                    enabled = dataSaver != DataSaver.NONE,
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = sourcePreferences.dataSaverIgnoreJpeg(),
                    title = stringResource(AYMR.strings.data_saver_ignore_jpeg),
                    enabled = dataSaver != DataSaver.NONE,
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = sourcePreferences.dataSaverIgnoreGif(),
                    title = stringResource(AYMR.strings.data_saver_ignore_gif),
                    enabled = dataSaver != DataSaver.NONE,
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = sourcePreferences.dataSaverImageQuality(),
                    entries = listOf(
                        "10%",
                        "20%",
                        "40%",
                        "50%",
                        "70%",
                        "80%",
                        "90%",
                        "95%",
                    ).associateBy { it.trimEnd('%').toInt() }.toPersistentMap(),
                    title = stringResource(AYMR.strings.data_saver_image_quality),
                    subtitle = stringResource(AYMR.strings.data_saver_image_quality_summary),
                    enabled = dataSaver != DataSaver.NONE,
                ),
                kotlin.run {
                    val dataSaverImageFormatJpeg by sourcePreferences.dataSaverImageFormatJpeg().collectAsState()
                    Preference.PreferenceItem.SwitchPreference(
                        preference = sourcePreferences.dataSaverImageFormatJpeg(),
                        title = stringResource(AYMR.strings.data_saver_image_format),
                        subtitle = if (dataSaverImageFormatJpeg) {
                            stringResource(AYMR.strings.data_saver_image_format_summary_on)
                        } else {
                            stringResource(AYMR.strings.data_saver_image_format_summary_off)
                        },
                        enabled = dataSaver != DataSaver.NONE && dataSaver != DataSaver.RESMUSH_IT,
                    )
                },
                Preference.PreferenceItem.SwitchPreference(
                    preference = sourcePreferences.dataSaverColorBW(),
                    title = stringResource(AYMR.strings.data_saver_color_bw),
                    enabled = dataSaver == DataSaver.BANDWIDTH_HERO,
                ),
            ),
        )
    }

    @Composable
    private fun getPagedPreferences(readerPreferences: ReaderPreferences): List<Preference> {
        val navModePref = readerPreferences.navigationModePager()
        val imageScaleTypePref = readerPreferences.imageScaleType()
        val dualPageSplitPref = readerPreferences.dualPageSplitPaged()
        val rotateToFitPref = readerPreferences.dualPageRotateToFit()

        val navMode by navModePref.collectAsState()
        val customTapZonesPref = readerPreferences.customTapZoneActions()
        val customTapZones by customTapZonesPref.collectAsState()
        val imageScaleType by imageScaleTypePref.collectAsState()
        val dualPageSplit by dualPageSplitPref.collectAsState()
        val rotateToFit by rotateToFitPref.collectAsState()

        return listOf(
            Preference.PreferenceItem.ListPreference(
                preference = navModePref,
                entries = ReaderPreferences.TapZones
                    .mapIndexed { index, it -> index to stringResource(it) }
                    .toMap()
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_viewer_nav),
            ),
            Preference.PreferenceItem.CustomPreference(
                title = stringResource(MR.strings.pref_custom_tap_zones),
            ) {
                if (navMode == 6) {
                    BasePreferenceWidget(
                        title = stringResource(MR.strings.pref_custom_tap_zones),
                        subcomponent = {
                            ReaderTapZonesEditor(
                                serializedActions = customTapZones,
                                onSerializedActionsChange = customTapZonesPref::set,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        },
                    )
                }
            },
            Preference.PreferenceItem.ListPreference(
                preference = readerPreferences.pagerNavInverted(),
                entries = persistentListOf(
                    ReaderPreferences.TappingInvertMode.NONE,
                    ReaderPreferences.TappingInvertMode.HORIZONTAL,
                    ReaderPreferences.TappingInvertMode.VERTICAL,
                    ReaderPreferences.TappingInvertMode.BOTH,
                )
                    .associateWith { stringResource(it.titleRes) }
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_read_with_tapping_inverted),
                enabled = navMode != 5,
            ),
            Preference.PreferenceItem.ListPreference(
                preference = imageScaleTypePref,
                entries = ReaderPreferences.ImageScaleType
                    .mapIndexed { index, it -> index + 1 to stringResource(it) }
                    .toMap()
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_image_scale_type),
            ),
            Preference.PreferenceItem.ListPreference(
                preference = readerPreferences.zoomStart(),
                entries = ReaderPreferences.ZoomStart
                    .mapIndexed { index, it -> index + 1 to stringResource(it) }
                    .toMap()
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_zoom_start),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.cropBorders(),
                title = stringResource(MR.strings.pref_crop_borders),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.landscapeZoom(),
                title = stringResource(MR.strings.pref_landscape_zoom),
                enabled = imageScaleType == 1 || imageScaleType == 6,
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.navigateToPan(),
                title = stringResource(MR.strings.pref_navigate_pan),
                enabled = navMode != 5,
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = dualPageSplitPref,
                title = stringResource(MR.strings.pref_dual_page_split),
                onValueChanged = {
                    rotateToFitPref.set(false)
                    true
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.dualPageInvertPaged(),
                title = stringResource(MR.strings.pref_dual_page_invert),
                subtitle = stringResource(MR.strings.pref_dual_page_invert_summary),
                enabled = dualPageSplit,
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = rotateToFitPref,
                title = stringResource(MR.strings.pref_page_rotate),
                onValueChanged = {
                    dualPageSplitPref.set(false)
                    true
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.dualPageRotateToFitInvert(),
                title = stringResource(MR.strings.pref_page_rotate_invert),
                enabled = rotateToFit,
            ),
        )
    }

    @Composable
    private fun getWebtoonPreferences(readerPreferences: ReaderPreferences): List<Preference> {
        val numberFormat = remember { NumberFormat.getPercentInstance() }

        val navModePref = readerPreferences.navigationModeWebtoon()
        val dualPageSplitPref = readerPreferences.dualPageSplitWebtoon()
        val rotateToFitPref = readerPreferences.dualPageRotateToFitWebtoon()
        val webtoonSidePaddingPref = readerPreferences.webtoonSidePadding()

        val navMode by navModePref.collectAsState()
        val customTapZonesPref = readerPreferences.customTapZoneActions()
        val customTapZones by customTapZonesPref.collectAsState()
        val dualPageSplit by dualPageSplitPref.collectAsState()
        val rotateToFit by rotateToFitPref.collectAsState()
        val webtoonSidePadding by webtoonSidePaddingPref.collectAsState()

        return listOf(
            Preference.PreferenceItem.ListPreference(
                preference = navModePref,
                entries = ReaderPreferences.TapZones
                    .mapIndexed { index, it -> index to stringResource(it) }
                    .toMap()
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_viewer_nav),
            ),
            Preference.PreferenceItem.CustomPreference(
                title = stringResource(MR.strings.pref_custom_tap_zones),
            ) {
                if (navMode == 6) {
                    BasePreferenceWidget(
                        title = stringResource(MR.strings.pref_custom_tap_zones),
                        subcomponent = {
                            ReaderTapZonesEditor(
                                serializedActions = customTapZones,
                                onSerializedActionsChange = customTapZonesPref::set,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        },
                    )
                }
            },
            Preference.PreferenceItem.ListPreference(
                preference = readerPreferences.webtoonNavInverted(),
                entries = persistentListOf(
                    ReaderPreferences.TappingInvertMode.NONE,
                    ReaderPreferences.TappingInvertMode.HORIZONTAL,
                    ReaderPreferences.TappingInvertMode.VERTICAL,
                    ReaderPreferences.TappingInvertMode.BOTH,
                )
                    .associateWith { stringResource(it.titleRes) }
                    .toImmutableMap(),
                title = stringResource(MR.strings.pref_read_with_tapping_inverted),
                enabled = navMode != 5,
            ),
            Preference.PreferenceItem.SliderPreference(
                value = webtoonSidePadding,
                valueRange = ReaderPreferences.let {
                    it.WEBTOON_PADDING_MIN..it.WEBTOON_PADDING_MAX
                },
                title = stringResource(MR.strings.pref_webtoon_side_padding),
                subtitle = numberFormat.format(webtoonSidePadding / 100f),
                onValueChanged = {
                    webtoonSidePaddingPref.set(it)
                    true
                },
            ),
            Preference.PreferenceItem.ListPreference(
                preference = readerPreferences.readerHideThreshold(),
                entries = persistentMapOf(
                    ReaderPreferences.ReaderHideThreshold.HIGHEST to stringResource(MR.strings.pref_highest),
                    ReaderPreferences.ReaderHideThreshold.HIGH to stringResource(MR.strings.pref_high),
                    ReaderPreferences.ReaderHideThreshold.LOW to stringResource(MR.strings.pref_low),
                    ReaderPreferences.ReaderHideThreshold.LOWEST to stringResource(MR.strings.pref_lowest),
                ),
                title = stringResource(MR.strings.pref_hide_threshold),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.cropBordersWebtoon(),
                title = stringResource(MR.strings.pref_crop_borders),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.webtoonSmartFit(),
                title = stringResource(MR.strings.pref_webtoon_smart_fit),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = dualPageSplitPref,
                title = stringResource(MR.strings.pref_dual_page_split),
                onValueChanged = {
                    rotateToFitPref.set(false)
                    true
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.dualPageInvertWebtoon(),
                title = stringResource(MR.strings.pref_dual_page_invert),
                subtitle = stringResource(MR.strings.pref_dual_page_invert_summary),
                enabled = dualPageSplit,
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = rotateToFitPref,
                title = stringResource(MR.strings.pref_page_rotate),
                onValueChanged = {
                    dualPageSplitPref.set(false)
                    true
                },
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.dualPageRotateToFitInvertWebtoon(),
                title = stringResource(MR.strings.pref_page_rotate_invert),
                enabled = rotateToFit,
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.webtoonDoubleTapZoomEnabled(),
                title = stringResource(MR.strings.pref_double_tap_zoom),
            ),
            Preference.PreferenceItem.SwitchPreference(
                preference = readerPreferences.webtoonDisableZoomOut(),
                title = stringResource(MR.strings.pref_webtoon_disable_zoom_out),
            ),
        )
    }

    @Composable
    private fun getNavigationGroup(readerPreferences: ReaderPreferences): Preference.PreferenceGroup {
        val readWithVolumeKeysPref = readerPreferences.readWithVolumeKeys()
        val readWithVolumeKeys by readWithVolumeKeysPref.collectAsState()
        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_reader_navigation),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = readWithVolumeKeysPref,
                    title = stringResource(MR.strings.pref_read_with_volume_keys),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.readWithVolumeKeysInverted(),
                    title = stringResource(MR.strings.pref_read_with_volume_keys_inverted),
                    enabled = readWithVolumeKeys,
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = readerPreferences.bottomBarPosition(),
                    entries = ReaderPreferences.BottomBarPosition.entries
                        .associateWith { stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(MR.strings.pref_bottom_bar_position),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.enablePinchToZoom(),
                    title = stringResource(MR.strings.pref_zoom_dual_taps),
                    subtitle = stringResource(MR.strings.pref_zoom_dual_taps_summary),
                ),
            ),
        )
    }

    @Composable
    private fun getActionsGroup(readerPreferences: ReaderPreferences): Preference.PreferenceGroup {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_reader_actions),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.readWithLongTap(),
                    title = stringResource(MR.strings.pref_read_with_long_tap),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = readerPreferences.folderPerManga(),
                    title = stringResource(MR.strings.pref_create_folder_per_manga),
                    subtitle = stringResource(MR.strings.pref_create_folder_per_manga_summary),
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.pref_reset_viewer_flags),
                    subtitle = stringResource(MR.strings.pref_reset_viewer_flags_summary),
                    onClick = {
                        scope.launchNonCancellable {
                            val success = Injekt.get<ResetMangaViewerFlags>().await()
                            withUIContext {
                                val message = if (success) {
                                    MR.strings.pref_reset_viewer_flags_success
                                } else {
                                    MR.strings.pref_reset_viewer_flags_error
                                }
                                context.toast(message)
                            }
                        }
                    },
                ),
            ),
        )
    }
}
