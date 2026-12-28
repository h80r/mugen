package eu.kanade.presentation.more.settings.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.more.auroraPrimaryMenuTitleTextStyle
import eu.kanade.presentation.more.settings.AURORA_SETTINGS_CARD_HORIZONTAL_INSET
import eu.kanade.presentation.more.settings.AuroraTopBarIconButton
import eu.kanade.presentation.more.settings.SettingsScaffold
import eu.kanade.presentation.more.settings.canScroll
import eu.kanade.presentation.more.settings.rememberResolvedSettingsUiStyle
import eu.kanade.presentation.more.settings.settingsSelectionBackgroundColor
import eu.kanade.presentation.more.settings.settingsSelectionBorderColor
import eu.kanade.presentation.more.settings.widget.AuroraSettingsCard
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.theme.LocalIsDefaultAppUiFont
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.LocalAppHaptics
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

object SettingsMainScreen : Screen() {
    @Composable
    override fun Content() {
        Content(twoPane = false)
    }

    /** With [twoPane], the navigator is the one of the other pane, whose screen is highlighted here. */
    @Composable
    fun Content(twoPane: Boolean) {
        val navigator = LocalNavigator.currentOrThrow
        val backPress = LocalBackPress.currentOrThrow
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val darkRimLightEnabled by uiPreferences.auroraDarkRimLightEnabled().collectAsState()
        val state = rememberLazyListState()

        val selectedScreen = navigator.items.first().takeIf { twoPane }
        var openCard by rememberSaveable { mutableStateOf(selectedScreen?.let(SettingsCard::of)) }
        LaunchedEffect(selectedScreen) {
            selectedScreen?.let(SettingsCard::of)?.let { openCard = it }
        }

        SettingsScaffold(
            title = stringResource(MR.strings.label_settings),
            uiStyle = rememberResolvedSettingsUiStyle(),
            onBackPressed = backPress::invoke,
            topBarCanScroll = { state.canScroll() },
            actions = {
                AuroraTopBarIconButton(
                    onClick = { navigator.navigate(SettingsSearchScreen(), twoPane) },
                    icon = Icons.Outlined.Search,
                    contentDescription = stringResource(MR.strings.action_search),
                )
            },
        ) { contentPadding ->
            LazyColumn(
                state = state,
                contentPadding = contentPadding,
            ) {
                items(items = SettingsCard.entries, key = { it.name }) { card ->
                    ExpandableCard(
                        card = card,
                        isOpen = card == openCard,
                        selectedScreen = selectedScreen,
                        darkRimLightEnabled = darkRimLightEnabled,
                        onToggle = { openCard = if (card == openCard) null else card },
                        onItemClick = { navigator.navigate(it.screen, twoPane) },
                    )
                }
            }
        }
    }

    private fun Navigator.navigate(screen: VoyagerScreen, twoPane: Boolean) {
        if (twoPane) replaceAll(screen) else push(screen)
    }
}

@Composable
private fun ExpandableCard(
    card: SettingsCard,
    isOpen: Boolean,
    selectedScreen: VoyagerScreen?,
    darkRimLightEnabled: Boolean,
    onToggle: () -> Unit,
    onItemClick: (SettingsNavigationItem) -> Unit,
) {
    val isEInk = AuroraTheme.colors.isEInk
    val scope = rememberCoroutineScope()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val toggle: () -> Unit = {
        onToggle()
        if (!isOpen) {
            scope.launch {
                // The card that closes and this one only have their final sizes after the animation.
                delay(if (isEInk) 50 else 400)
                bringIntoViewRequester.bringIntoView()
            }
        }
    }

    AuroraSettingsCard(
        modifier = Modifier
            .padding(horizontal = AURORA_SETTINGS_CARD_HORIZONTAL_INSET)
            .bringIntoViewRequester(bringIntoViewRequester),
        darkRimLightEnabled = darkRimLightEnabled,
    ) {
        Column {
            CardHeader(card = card, isOpen = isOpen, onToggle = toggle)
            AnimatedVisibility(
                visible = isOpen,
                enter = if (isEInk) EnterTransition.None else fadeIn() + expandVertically(),
                exit = if (isEInk) ExitTransition.None else fadeOut() + shrinkVertically(),
            ) {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    card.items.forEach { item ->
                        CardItem(
                            item = item,
                            selected = selectedScreen != null && item.opens(selectedScreen),
                            onClick = { onItemClick(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardHeader(card: SettingsCard, isOpen: Boolean, onToggle: () -> Unit) {
    val colors = AuroraTheme.colors
    val appHaptics = LocalAppHaptics.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (isOpen) 180f else 0f,
        animationSpec = if (colors.isEInk) snap() else spring(),
        label = "chevron",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                appHaptics.tap()
                onToggle()
            }
            .semantics {
                val toggle = {
                    onToggle()
                    true
                }
                if (isOpen) collapse(action = toggle) else expand(action = toggle)
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = card.icon,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        TitleAndSummary(
            title = stringResource(card.titleRes),
            summary = card.items.map { stringResource(it.titleRes) }.joinToString(" · ").takeIf { !isOpen },
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Outlined.ExpandMore,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.rotate(chevronRotation),
        )
    }
}

@Composable
private fun CardItem(item: SettingsNavigationItem, selected: Boolean, onClick: () -> Unit) {
    val appHaptics = LocalAppHaptics.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier
                        .background(settingsSelectionBackgroundColor())
                        .border(width = 1.dp, color = settingsSelectionBorderColor(), shape = shape)
                } else {
                    Modifier
                },
            )
            .clickable {
                appHaptics.tap()
                onClick()
            }
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemIcon(item.icon)
        Spacer(modifier = Modifier.width(16.dp))
        TitleAndSummary(title = stringResource(item.titleRes), summary = item.subtitleText())
    }
}

@Composable
private fun ItemIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = AuroraTheme.colors.textSecondary,
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(20.dp),
    )
}

@Composable
private fun TitleAndSummary(title: String, summary: String?, modifier: Modifier = Modifier) {
    val colors = AuroraTheme.colors
    Column(modifier = modifier) {
        Text(
            text = title,
            color = colors.textPrimary,
            style = auroraPrimaryMenuTitleTextStyle(
                baseStyle = MaterialTheme.typography.bodyLarge,
                useMediumWeight = LocalIsDefaultAppUiFont.current,
            ),
        )
        if (!summary.isNullOrBlank()) {
            Text(
                text = summary,
                color = colors.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
