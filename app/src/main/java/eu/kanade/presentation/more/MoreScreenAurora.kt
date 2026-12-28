package eu.kanade.presentation.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.h80r.mugen.R
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.AuroraBackground
import eu.kanade.presentation.components.AuroraFrostDialog
import eu.kanade.presentation.components.LocalHostScaffoldContentPadding
import eu.kanade.presentation.more.settings.AuroraTopBarTitleText
import eu.kanade.presentation.more.settings.auroraCardStyle
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.theme.LocalIsDefaultAppUiFont
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.LocalAppHaptics
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

@Composable
fun MoreScreenAurora(
    layout: MoreLayout,
    downloadedOnly: Boolean,
    incognitoMode: Boolean,
    onSearchClick: () -> Unit,
    onEntryClick: (MoreEntry) -> Unit,
) {
    val hostScaffoldContentPadding = LocalHostScaffoldContentPadding.current
    val bottomContentPadding = (hostScaffoldContentPadding?.calculateBottomPadding() ?: 0.dp) + 24.dp
    var showIncognitoInfo by rememberSaveable { mutableStateOf(false) }

    AuroraBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = bottomContentPadding),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.heightIn(min = 40.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        AuroraTopBarTitleText(title = stringResource(AYMR.strings.aurora_more))
                    }
                }
            }
            item {
                MoreSearchField(onClick = onSearchClick)
                Spacer(modifier = Modifier.height(12.dp))
            }
            item {
                MoreGrid(entries = layout.grid, onEntryClick = onEntryClick)
                Spacer(modifier = Modifier.height(12.dp))
            }
            item {
                MoreModes(
                    entries = layout.modes,
                    isOn = { if (it == MoreEntry.Incognito) incognitoMode else downloadedOnly },
                    onEntryClick = onEntryClick,
                    onIncognitoInfoClick = { showIncognitoInfo = true },
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            items(items = layout.list, key = { it.name }) { entry ->
                MoreListItem(
                    title = stringResource(entry.titleRes),
                    icon = entry.icon(),
                    subtitle = when (entry) {
                        MoreEntry.DebugAppUpdatePreview ->
                            stringResource(AYMR.strings.debug_app_update_preview_summary)
                        MoreEntry.DebugUpdatedChangelogPreview ->
                            stringResource(AYMR.strings.debug_updated_changelog_preview_summary)
                        else -> null
                    },
                    onClick = { onEntryClick(entry) },
                )
            }
        }
    }

    if (showIncognitoInfo) {
        MoreIncognitoInfoDialog(onDismiss = { showIncognitoInfo = false })
    }
}

@Composable
private fun MoreSearchField(onClick: () -> Unit) {
    val colors = AuroraTheme.colors
    MoreCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(AYMR.strings.more_search_hint),
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

/** Shortcuts in as many equal columns as their titles allow without breaking a line. */
@Composable
private fun MoreGrid(entries: List<MoreEntry>, onEntryClick: (MoreEntry) -> Unit) {
    val colors = AuroraTheme.colors
    val titles = entries.map { stringResource(it.titleRes) }
    MoreColumns(
        items = entries,
        titles = titles,
        columnOptions = listOf(4, 2, 1),
        reservedWidth = GRID_TILE_PADDING * 2 + ICON_SIZE + GRID_TILE_ICON_GAP,
    ) { entry, modifier ->
        MoreCard(onClick = { onEntryClick(entry) }, modifier = modifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = GRID_TILE_PADDING, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = entry.icon(),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(ICON_SIZE),
                )
                Spacer(modifier = Modifier.width(GRID_TILE_ICON_GAP))
                Text(
                    text = stringResource(entry.titleRes),
                    color = colors.textPrimary,
                    style = moreTitleStyle(),
                )
            }
        }
    }
}

/** The mode switches: the whole tile toggles, and the state is written, not only colored. */
@Composable
private fun MoreModes(
    entries: List<MoreEntry>,
    isOn: (MoreEntry) -> Boolean,
    onEntryClick: (MoreEntry) -> Unit,
    onIncognitoInfoClick: () -> Unit,
) {
    val colors = AuroraTheme.colors
    MoreColumns(
        items = entries,
        titles = entries.map { stringResource(it.titleRes) },
        columnOptions = listOf(2, 1),
        reservedWidth = GRID_TILE_PADDING * 2,
    ) { entry, modifier ->
        val on = isOn(entry)
        val state = stringResource(if (on) AYMR.strings.more_mode_on else AYMR.strings.more_mode_off)
        MoreCard(
            onClick = { onEntryClick(entry) },
            active = on,
            modifier = modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(on)
                stateDescription = state
            },
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = GRID_TILE_PADDING, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(
                        imageVector = entry.icon(),
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(ICON_SIZE),
                    )
                    if (entry == MoreEntry.Incognito) {
                        IconButton(onClick = onIncognitoInfoClick) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = stringResource(AYMR.strings.more_incognito_info_title),
                                tint = colors.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.padding(start = GRID_TILE_PADDING, end = GRID_TILE_PADDING, bottom = 8.dp),
                ) {
                    Text(
                        text = stringResource(entry.titleRes),
                        color = colors.textPrimary,
                        style = moreTitleStyle(),
                    )
                    Text(
                        text = state,
                        color = if (on) colors.textPrimary else colors.textSecondary,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

/**
 * Lays [items] out in the first of [columnOptions] where every title fits on one line, given the
 * [reservedWidth] each tile spends on everything else. Tiles on a row share the same height.
 */
@Composable
private fun MoreColumns(
    items: List<MoreEntry>,
    titles: List<String>,
    columnOptions: List<Int>,
    reservedWidth: Dp,
    tile: @Composable (MoreEntry, Modifier) -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val style = moreTitleStyle()
    val density = LocalDensity.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = remember(titles, style, density, maxWidth) {
            val widestTitle = titles.maxOfOrNull { textMeasurer.measure(it, style, maxLines = 1).size.width } ?: 0
            resolveMoreColumns(
                columnOptions = columnOptions,
                availableWidth = maxWidth.value,
                spacing = TILE_SPACING.value,
                tileWidth = with(density) { widestTitle.toDp() }.value + reservedWidth.value,
            )
        }
        Column {
            items.chunked(columns).forEach { row ->
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(TILE_SPACING),
                ) {
                    row.forEach { tile(it, Modifier.weight(1f).fillMaxHeight()) }
                    repeat(columns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun MoreListItem(
    title: String,
    icon: ImageVector,
    subtitle: String?,
    onClick: () -> Unit,
) {
    val colors = AuroraTheme.colors
    MoreCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(ICON_SIZE),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    color = colors.textPrimary,
                    style = moreTitleStyle(),
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = AuroraTheme.colors
    val appHaptics = LocalAppHaptics.current
    val uiPreferences = remember { Injekt.get<UiPreferences>() }
    val darkRimLightEnabled by uiPreferences.auroraDarkRimLightEnabled().collectAsState()

    Card(
        onClick = {
            appHaptics.tap()
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AURORA_MORE_CARD_VERTICAL_INSET)
            .auroraCardStyle(colors, MORE_CARD_SHAPE, applyDarkRimLight = darkRimLightEnabled),
        shape = MORE_CARD_SHAPE,
        colors = CardDefaults.cardColors(
            containerColor = when {
                active && !colors.isEInk -> resolveAuroraMoreCheckedTrackColor(colors)
                !colors.isDark && !colors.isEInk -> Color.Transparent
                else -> resolveAuroraMoreCardContainerColor(colors)
            },
        ),
        border = when {
            active -> BorderStroke(width = if (colors.isEInk) 3.dp else 1.dp, color = colors.accent)
            colors.isEInk -> BorderStroke(width = 1.dp, color = resolveAuroraMoreCardBorderColor(colors))
            else -> null
        },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        content()
    }
}

@Composable
private fun MoreIncognitoInfoDialog(onDismiss: () -> Unit) {
    val colors = AuroraTheme.colors
    AuroraFrostDialog(
        onDismiss = onDismiss,
        title = stringResource(AYMR.strings.more_incognito_info_title),
        closeLabel = stringResource(MR.strings.action_close),
        contentSpacing = 12.dp,
    ) {
        listOf(
            AYMR.strings.more_incognito_info_history,
            AYMR.strings.more_incognito_info_trackers,
            AYMR.strings.more_incognito_info_extensions,
        ).forEach {
            Text(
                text = stringResource(it),
                color = colors.textPrimary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun moreTitleStyle(): TextStyle = auroraPrimaryMenuTitleTextStyle(
    baseStyle = MaterialTheme.typography.bodyLarge,
    useMediumWeight = LocalIsDefaultAppUiFont.current,
)

@Composable
private fun MoreEntry.icon(): ImageVector = when (this) {
    MoreEntry.History -> Icons.Outlined.History
    MoreEntry.Updates -> ImageVector.vectorResource(id = R.drawable.ic_updates_outline_24dp)
    MoreEntry.Stats -> Icons.Filled.QueryStats
    MoreEntry.Quotes -> Icons.Outlined.FormatQuote
    MoreEntry.Explore -> Icons.Outlined.Explore
    MoreEntry.Sources -> Icons.Outlined.Dns
    MoreEntry.DownloadedOnly -> Icons.Filled.CloudOff
    MoreEntry.Incognito -> Icons.Outlined.VisibilityOff
    MoreEntry.Settings -> Icons.Filled.Settings
    MoreEntry.DebugAppUpdatePreview, MoreEntry.DebugUpdatedChangelogPreview -> Icons.Outlined.NewReleases
}

private val MORE_CARD_SHAPE = RoundedCornerShape(20.dp)
private val ICON_SIZE = 24.dp
private val TILE_SPACING = 8.dp
private val GRID_TILE_PADDING = 16.dp
private val GRID_TILE_ICON_GAP = 12.dp
