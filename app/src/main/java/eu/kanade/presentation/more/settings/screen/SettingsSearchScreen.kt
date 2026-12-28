package eu.kanade.presentation.more.settings.screen

import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.UpIcon
import eu.kanade.presentation.more.MoreEntry
import eu.kanade.presentation.more.settings.AURORA_SETTINGS_CARD_HORIZONTAL_INSET
import eu.kanade.presentation.more.settings.AURORA_SETTINGS_CARD_SHAPE
import eu.kanade.presentation.more.settings.AuroraSettingsTopBarChrome
import eu.kanade.presentation.more.settings.AuroraTopBarIconButton
import eu.kanade.presentation.more.settings.LocalSettingsUiStyle
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.SettingsAuroraBackground
import eu.kanade.presentation.more.settings.SettingsUiStyle
import eu.kanade.presentation.more.settings.auroraCardStyle
import eu.kanade.presentation.more.settings.canScroll
import eu.kanade.presentation.more.settings.rememberResolvedSettingsUiStyle
import eu.kanade.presentation.more.settings.screen.about.OpenSourceLicensesScreen
import eu.kanade.presentation.more.settings.screen.about.SupportProjectScreen
import eu.kanade.presentation.more.settings.screen.advanced.ClearAnimeDatabaseScreen
import eu.kanade.presentation.more.settings.screen.advanced.ClearDatabaseScreen
import eu.kanade.presentation.more.settings.screen.advanced.ClearNovelDatabaseScreen
import eu.kanade.presentation.more.settings.screen.anilist.AnilistImportScreen
import eu.kanade.presentation.more.settings.screen.appearance.AppLanguageScreen
import eu.kanade.presentation.more.settings.screen.browse.AnimeExtensionStoreScreen
import eu.kanade.presentation.more.settings.screen.browse.MangaExtensionStoreScreen
import eu.kanade.presentation.more.settings.screen.browse.NovelExtensionStoreScreen
import eu.kanade.presentation.more.settings.screen.data.CloudSyncOptionsScreen
import eu.kanade.presentation.more.settings.screen.data.CreateBackupScreen
import eu.kanade.presentation.more.settings.screen.debug.DebugInfoScreen
import eu.kanade.presentation.more.settings.screen.discovery.DiscoverySourcesScreen
import eu.kanade.presentation.more.settings.screen.player.custombutton.PlayerSettingsCustomButtonScreen
import eu.kanade.presentation.more.settings.screen.player.editor.PlayerSettingsEditorScreen
import eu.kanade.presentation.more.settings.screen.player.layout.PlayerSettingsLayoutScreen
import eu.kanade.presentation.more.settings.screen.shikimori.ShikimoriImportScreen
import eu.kanade.presentation.more.settings.settingsSubtitleColor
import eu.kanade.presentation.more.settings.settingsTitleColor
import eu.kanade.presentation.more.settings.translation.AiTranslationSettingsScreen
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.ui.category.CategoryOptionsScreen
import eu.kanade.tachiyomi.ui.download.DownloadsTab
import eu.kanade.tachiyomi.ui.home.LocalHomeHazeState
import eu.kanade.tachiyomi.ui.libraryUpdateError.LibraryUpdateErrorScreen
import eu.kanade.tachiyomi.ui.more.route
import eu.kanade.tachiyomi.ui.player.layout.PlayerLayoutOrientation
import kotlinx.coroutines.launch
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.util.collectAsState
import tachiyomi.presentation.core.util.runOnEnterKeyPressed
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.text.Normalizer
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

class SettingsSearchScreen : Screen() {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val uiStyle = rememberResolvedSettingsUiStyle()
        val isAurora = uiStyle == SettingsUiStyle.Aurora
        val auroraColors = AuroraTheme.colors
        val softKeyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        val focusRequester = remember { FocusRequester() }
        val listState = rememberLazyListState()
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val darkRimLightEnabled by uiPreferences.auroraDarkRimLightEnabled().collectAsState()
        val topBarState = rememberTopAppBarState()
        val topBarScrollBehavior = if (isAurora) {
            TopAppBarDefaults.enterAlwaysScrollBehavior(
                state = topBarState,
                canScroll = { listState.canScroll() },
            )
        } else {
            TopAppBarDefaults.pinnedScrollBehavior(topBarState)
        }

        // Hide keyboard on change screen
        DisposableEffect(Unit) {
            onDispose {
                softKeyboardController?.hide()
            }
        }

        // Hide keyboard on outside text field is touched
        LaunchedEffect(listState.isScrollInProgress) {
            if (listState.isScrollInProgress) {
                focusManager.clearFocus()
            }
        }

        // Request text field focus on launch
        LaunchedEffect(focusRequester) {
            focusRequester.requestFocus()
        }

        val textFieldState = rememberTextFieldState()
        CompositionLocalProvider(LocalSettingsUiStyle provides uiStyle) {
            Scaffold(
                containerColor = if (isAurora) Color.Transparent else MaterialTheme.colorScheme.background,
                topBarScrollBehavior = topBarScrollBehavior,
                topBar = {
                    if (isAurora) {
                        AuroraSettingsTopBarChrome(topBarScrollBehavior) {
                            Column {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color.Transparent,
                                    ),
                                    navigationIcon = {
                                        val canPop = remember { navigator.canPop }
                                        if (canPop) {
                                            AuroraTopBarIconButton(
                                                onClick = navigator::pop,
                                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = stringResource(
                                                    MR.strings.action_bar_up_description,
                                                ),
                                                hazeState = LocalHomeHazeState.current,
                                            )
                                        }
                                    },
                                    title = {
                                        BasicTextField(
                                            state = textFieldState,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .auroraCardStyle(
                                                    colors = auroraColors,
                                                    shape = AURORA_SETTINGS_CARD_SHAPE,
                                                    applyModifierBackgroundInDark = true,
                                                    applyDarkRimLight = darkRimLightEnabled,
                                                )
                                                .clip(AURORA_SETTINGS_CARD_SHAPE)
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                                .focusRequester(focusRequester)
                                                .runOnEnterKeyPressed(action = focusManager::clearFocus),
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                color = auroraColors.textPrimary,
                                            ),
                                            lineLimits = TextFieldLineLimits.SingleLine,
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                            onKeyboardAction = { focusManager.clearFocus() },
                                            cursorBrush = SolidColor(auroraColors.accent),
                                            decorator = {
                                                if (textFieldState.text.isEmpty()) {
                                                    Text(
                                                        text = stringResource(
                                                            AYMR.strings.more_search_hint,
                                                        ),
                                                        color = auroraColors.textSecondary,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                    )
                                                }
                                                it()
                                            },
                                        )
                                    },
                                    actions = {
                                        if (textFieldState.text.isNotEmpty()) {
                                            IconButton(onClick = { textFieldState.clearText() }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = null,
                                                    tint = auroraColors.accent,
                                                )
                                            }
                                        }
                                    },
                                )
                                HorizontalDivider(
                                    color = auroraColors.textSecondary.copy(alpha = 0.18f),
                                )
                            }
                        }
                    } else {
                        Column {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(),
                                navigationIcon = {
                                    val canPop = remember { navigator.canPop }
                                    if (canPop) {
                                        IconButton(onClick = navigator::pop) {
                                            UpIcon()
                                        }
                                    }
                                },
                                title = {
                                    BasicTextField(
                                        state = textFieldState,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(0.dp))
                                            .focusRequester(focusRequester)
                                            .runOnEnterKeyPressed(action = focusManager::clearFocus),
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        lineLimits = TextFieldLineLimits.SingleLine,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        onKeyboardAction = { focusManager.clearFocus() },
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        decorator = {
                                            if (textFieldState.text.isEmpty()) {
                                                Text(
                                                    text = stringResource(
                                                        AYMR.strings.more_search_hint,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                )
                                            }
                                            it()
                                        },
                                    )
                                },
                                actions = {
                                    if (textFieldState.text.isNotEmpty()) {
                                        IconButton(onClick = { textFieldState.clearText() }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                },
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                    }
                },
            ) { contentPadding ->
                val contentBody: @Composable () -> Unit = {
                    SearchResult(
                        searchKey = textFieldState.text.toString(),
                        listState = listState,
                        contentPadding = contentPadding,
                        darkRimLightEnabled = darkRimLightEnabled,
                    ) { result ->
                        SearchableSettings.highlightKey = result.highlightKey
                        if (result.outsideSettings) {
                            // Main screens need the root navigator, not the one inside Settings
                            generateSequence(navigator) { it.parent }.last().push(result.route)
                        } else {
                            navigator.replace(result.route)
                        }
                    }
                }
                if (isAurora) {
                    SettingsAuroraBackground(modifier = Modifier.fillMaxSize()) {
                        contentBody()
                    }
                } else {
                    contentBody()
                }
            }
        }
    }
}

@Composable
private fun SearchResult(
    searchKey: String,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    darkRimLightEnabled: Boolean = true,
    onItemClick: (SearchResultItem) -> Unit,
) {
    if (searchKey.isEmpty()) return

    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val context = LocalContext.current

    val index = getIndex()
    val settingsTitle = stringResource(MR.strings.label_settings)
    val moreTitle = stringResource(AYMR.strings.aurora_more)
    val screens = buildList {
        MoreEntry.entries.forEach { entry ->
            val route = entry.route() ?: return@forEach
            if (entry in unlistedMoreEntries) return@forEach
            add(
                SearchResultItem(
                    route = route,
                    title = stringResource(entry.titleRes),
                    breadcrumbs = moreTitle,
                    highlightKey = null,
                    outsideSettings = true,
                ),
            )
        }
        add(
            SearchResultItem(
                route = DownloadsTab,
                title = stringResource(AYMR.strings.aurora_downloads),
                breadcrumbs = stringResource(AYMR.strings.label_titles),
                highlightKey = null,
                outsideSettings = true,
            ),
        )
        add(
            SearchResultItem(
                route = LibraryUpdateErrorScreen(),
                title = stringResource(AYMR.strings.option_label_library_update_errors),
                breadcrumbs = stringResource(AYMR.strings.aurora_updates),
                highlightKey = null,
                outsideSettings = true,
            ),
        )
        index.forEach { data ->
            add(
                SearchResultItem(
                    route = data.route,
                    title = data.breadcrumbNodes.last(),
                    breadcrumbs = getLocalizedBreadcrumb(
                        nodes = listOf(settingsTitle) + data.breadcrumbNodes.dropLast(1),
                        isLtr = isLtr,
                    ),
                    highlightKey = null,
                ),
            )
        }
    }
    // Saved, so that coming back to the same search keeps the place in the list
    var shownSearchKey by rememberSaveable { mutableStateOf("") }
    val result by produceState<List<SearchResultItem>?>(initialValue = null, searchKey) {
        if (shownSearchKey != searchKey) {
            shownSearchKey = searchKey
            listState.requestScrollToItem(0)
        }
        val query = normalizeForSearch(searchKey)
        val matchingScreens = screens.filter { query in normalizeForSearch(it.title) }
        value = matchingScreens + index.asSequence()
            .flatMap { settingsData ->
                settingsData.contents.asSequence()
                    // Only search from enabled prefs and one with valid title
                    .filter { it.enabled && it.title.isNotBlank() }
                    // Flatten items contained inside *enabled* PreferenceGroup
                    .flatMap { p ->
                        when (p) {
                            is Preference.PreferenceGroup -> {
                                if (p.enabled) {
                                    p.preferenceItems.asSequence()
                                        .filter { it.enabled && it.title.isNotBlank() }
                                        .map { p.title to it }
                                } else {
                                    emptySequence()
                                }
                            }
                            is Preference.PreferenceItem<*> -> sequenceOf(null to p)
                        }
                    }
                    // Don't show info preference
                    .filterNot { it.second is Preference.PreferenceItem.InfoPreference }
                    // Filter by search query
                    .filter { (_, p) ->
                        val inTitle = query in normalizeForSearch(p.title)
                        val inSummary = p.subtitle?.let { query in normalizeForSearch(it) } ?: false
                        inTitle || inSummary
                    }
                    // Map result data
                    .map { (categoryTitle, p) ->
                        SearchResultItem(
                            route = settingsData.route,
                            title = p.title,
                            breadcrumbs = getLocalizedBreadcrumb(
                                nodes = buildList {
                                    add(MR.strings.label_settings.getString(context))
                                    addAll(settingsData.breadcrumbNodes)
                                    if (categoryTitle != null) add(categoryTitle)
                                },
                                isLtr = isLtr,
                            ),
                            highlightKey = p.title,
                        )
                    }
            }
            // The row that opens a screen would repeat the screen itself
            .filterNot { option -> matchingScreens.any { it.isOpenedBy(option) } }
            .take(MAX_OPTION_RESULTS)
            .toList()
    }

    // New results replace the list in place: fading between two lists would have both of them
    // fight over the same list state, which freezes the app.
    updateTransition(result, label = "results").Crossfade(
        contentKey = { it?.isEmpty() },
    ) {
        when {
            it == null -> {}
            it.isEmpty() -> {
                EmptyScreen(stringResource(MR.strings.no_results_found))
            }
            else -> {
                val isAurora = LocalSettingsUiStyle.current == SettingsUiStyle.Aurora
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = contentPadding,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    items(
                        items = it,
                        key = { i -> i.hashCode() },
                    ) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isAurora) {
                                        Modifier
                                            .padding(
                                                horizontal = AURORA_SETTINGS_CARD_HORIZONTAL_INSET,
                                                vertical = 6.dp,
                                            )
                                            .auroraCardStyle(
                                                colors = AuroraTheme.colors,
                                                shape = AURORA_SETTINGS_CARD_SHAPE,
                                                applyModifierBackgroundInDark = true,
                                                applyDarkRimLight = darkRimLightEnabled,
                                            )
                                            .clip(AURORA_SETTINGS_CARD_SHAPE)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onItemClick(item) }
                                .padding(
                                    horizontal = if (isAurora) 16.dp else 24.dp,
                                    vertical = 14.dp,
                                ),
                        ) {
                            Text(
                                text = item.title,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 2,
                                fontWeight = FontWeight.Normal,
                                color = settingsTitleColor(),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = item.breadcrumbs,
                                modifier = Modifier.paddingFromBaseline(top = 16.dp),
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 2,
                                color = settingsSubtitleColor(),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun getIndex(): List<SettingsData> {
    return settingsSearchEntries.map { entry ->
        SettingsData(
            route = entry.route,
            contents = entry.contents(),
            breadcrumbNodes = entry.breadcrumbRes.map { stringResource(it) },
        )
    }
}

private fun getLocalizedBreadcrumb(nodes: List<String>, isLtr: Boolean): String {
    return if (isLtr) {
        // This locale reads left to right.
        nodes.joinToString(" > ")
    } else {
        // This locale reads right to left.
        nodes.reversed().joinToString(" < ")
    }
}

/** Built from the cards, so a screen cannot be on a card and missing from the search. */
private val settingsSearchEntries by lazy {
    SettingsCard.entries.flatMap { card ->
        card.items.flatMap { searchEntries(it.screen, listOf(card.titleRes, it.titleRes)) }
    } + subScreens
}

/** Screens that are not on a card, under the path that leads to them. */
private val subScreens = listOf(
    subScreen(
        AiTranslationSettingsScreen(),
        AYMR.strings.settings_card_read_and_watch,
        AYMR.strings.settings_translation_and_dictionary,
        AYMR.strings.ai_translation_title,
    ),
    SettingsSearchEntry(
        CategoryOptionsScreen,
        listOf(
            MR.strings.pref_category_library,
            AYMR.strings.general_categories,
            CategoryOptionsTab.titleRes,
        ),
    ) { CategoryOptionsTab.getPreferences() },
    subScreen(
        LibraryUpdatePacingScreen,
        MR.strings.pref_category_library,
        AYMR.strings.settings_automatic_update,
        MR.strings.label_library_update_pacing,
    ),
    subScreen(
        DiscoverySourcesScreen(),
        MR.strings.pref_category_library,
        MR.strings.pref_entry_suggestions,
        AYMR.strings.settings_tab_fine_tuning,
        AYMR.strings.pref_discovery_sources_title,
    ),
    subScreen(
        SettingsEInkScreen,
        MR.strings.pref_category_appearance,
        AYMR.strings.settings_theme_and_fonts,
        AYMR.strings.pref_e_ink_profile,
    ),
    subScreen(
        AppLanguageScreen(),
        AYMR.strings.settings_card_app,
        AYMR.strings.settings_language_and_general,
        MR.strings.pref_app_language,
    ),
    extensionStoreScreen(AnimeExtensionStoreScreen(), AYMR.strings.label_anime_extension_repos),
    extensionStoreScreen(MangaExtensionStoreScreen(), AYMR.strings.label_manga_extension_repos),
    extensionStoreScreen(NovelExtensionStoreScreen(), AYMR.strings.label_novel_extension_repos),
    subScreen(
        CreateBackupScreen(),
        AYMR.strings.settings_card_data,
        AYMR.strings.settings_backup_and_cloud,
        MR.strings.pref_create_backup,
    ),
    subScreen(
        CloudSyncOptionsScreen(),
        AYMR.strings.settings_card_data,
        AYMR.strings.settings_backup_and_cloud,
        AYMR.strings.pref_cloud_sync_options,
    ),
    subScreen(
        ShikimoriImportScreen(),
        AYMR.strings.settings_card_data,
        AYMR.strings.settings_import_and_export,
        AYMR.strings.shikimori_import_title,
    ),
    subScreen(
        AnilistImportScreen(),
        AYMR.strings.settings_card_data,
        AYMR.strings.settings_import_and_export,
        AYMR.strings.anilist_import_title,
    ),
    subScreen(
        ClearDatabaseScreen(),
        AYMR.strings.settings_card_app,
        MR.strings.pref_category_advanced,
        AYMR.strings.pref_clear_manga_database,
    ),
    subScreen(
        ClearAnimeDatabaseScreen(),
        AYMR.strings.settings_card_app,
        MR.strings.pref_category_advanced,
        AYMR.strings.pref_clear_anime_database,
    ),
    subScreen(
        ClearNovelDatabaseScreen(),
        AYMR.strings.settings_card_app,
        MR.strings.pref_category_advanced,
        AYMR.strings.pref_clear_novel_database,
    ),
    subScreen(
        DebugInfoScreen(),
        AYMR.strings.settings_card_app,
        MR.strings.pref_category_advanced,
        MR.strings.pref_debug_info,
    ),
    subScreen(
        SupportProjectScreen(),
        AYMR.strings.settings_card_app,
        AYMR.strings.settings_about_and_help,
        MR.strings.support_project,
    ),
    subScreen(
        OpenSourceLicensesScreen(),
        AYMR.strings.settings_card_app,
        AYMR.strings.settings_about_and_help,
        MR.strings.licenses,
    ),
    playerAppearanceScreen(PlayerSettingsCustomButtonScreen, AYMR.strings.pref_player_custom_button),
    playerAppearanceScreen(
        PlayerSettingsLayoutScreen(PlayerLayoutOrientation.Portrait),
        AYMR.strings.pref_player_layout_portrait,
    ),
    playerAppearanceScreen(
        PlayerSettingsLayoutScreen(PlayerLayoutOrientation.Landscape),
        AYMR.strings.pref_player_layout_landscape,
    ),
    subScreen(
        PlayerSettingsEditorScreen,
        AYMR.strings.settings_card_read_and_watch,
        AYMR.strings.label_video_reading,
        AYMR.strings.pref_player_advanced,
        AYMR.strings.pref_player_editor,
    ),
)

private fun playerAppearanceScreen(screen: VoyagerScreen, titleRes: StringResource) = subScreen(
    screen,
    AYMR.strings.settings_card_read_and_watch,
    AYMR.strings.label_video_reading,
    MR.strings.pref_category_appearance,
    titleRes,
)

private fun extensionStoreScreen(screen: VoyagerScreen, titleRes: StringResource) = subScreen(
    screen,
    AYMR.strings.settings_card_sources_and_accounts,
    AYMR.strings.settings_sources_and_extensions,
    titleRes,
)

private fun subScreen(screen: VoyagerScreen, vararg breadcrumbRes: StringResource) =
    SettingsSearchEntry(screen, breadcrumbRes.toList()) {
        (screen as? SearchableSettings)?.getPreferences().orEmpty()
    }

private fun searchEntries(screen: VoyagerScreen, breadcrumbRes: List<StringResource>): List<SettingsSearchEntry> {
    return when (screen) {
        is SearchableSettings -> listOf(
            SettingsSearchEntry(screen, breadcrumbRes) { screen.getPreferences() },
        )
        is TabbedSettings -> listOf(SettingsSearchEntry(screen, breadcrumbRes)) +
            screen.tabs().mapIndexed { index, tab ->
                SettingsSearchEntry(SettingsTabScreen(screen, index), breadcrumbRes + tab.titleRes) {
                    tab.getPreferences()
                }
            }
        else -> listOf(SettingsSearchEntry(screen, breadcrumbRes))
    }
}

internal fun settingsSearchRouteScreens(): List<VoyagerScreen> = settingsSearchEntries.map { it.route }

private class SettingsSearchEntry(
    val route: VoyagerScreen,
    val breadcrumbRes: List<StringResource>,
    val contents: @Composable () -> List<Preference> = { emptyList() },
)

private data class SettingsData(
    val route: VoyagerScreen,
    val contents: List<Preference>,
    val breadcrumbNodes: List<String>,
)

private data class SearchResultItem(
    val route: VoyagerScreen,
    val title: String,
    val breadcrumbs: String,
    val highlightKey: String?,
    val outsideSettings: Boolean = false,
)

private fun SearchResultItem.isOpenedBy(option: SearchResultItem): Boolean =
    !outsideSettings && title == option.title && breadcrumbs in option.breadcrumbs

private val diacritics = Regex("""\p{Mn}+""")

/** Ignores case, accents and outer spaces, so that "historico" finds "Histórico". */
internal fun normalizeForSearch(text: String): String =
    Normalizer.normalize(text.trim(), Normalizer.Form.NFD).replace(diacritics, "").lowercase()

private const val MAX_OPTION_RESULTS = 30

private val unlistedMoreEntries = setOf(MoreEntry.DebugAppUpdatePreview, MoreEntry.DebugUpdatedChangelogPreview)
