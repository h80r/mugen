package eu.kanade.presentation.more.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.UserProfilePreferences
import eu.kanade.domain.ui.model.BottomNavAppearance
import eu.kanade.domain.ui.model.HomeHeroCtaMode
import eu.kanade.domain.ui.model.HomeHubRecentCardMode
import eu.kanade.domain.ui.model.NavTransitionMode
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.tachiyomi.ui.home.HomeHeaderLayoutEditorScreen
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableMap
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import tachiyomi.core.common.preference.Preference as PreferenceData

/** The navigation bar and the Explorar screen. */
object SettingsExploreScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.settings_bar_and_explore

    @Composable
    override fun getPreferences(): List<Preference> {
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val userProfilePreferences = remember { Injekt.get<UserProfilePreferences>() }

        return listOf(
            getNavigationGroup(uiPreferences = uiPreferences),
            getExploreGroup(
                uiPreferences = uiPreferences,
                userProfilePreferences = userProfilePreferences,
            ),
            getGreetingGroup(userProfilePreferences = userProfilePreferences),
        )
    }

    @Composable
    private fun getNavigationGroup(
        uiPreferences: UiPreferences,
    ): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_bar),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.bottomNavAppearance(),
                    entries = BottomNavAppearance.entries
                        .associateWith { stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_bottom_nav_appearance),
                    onValueChanged = { true },
                ),
                navBarTabSwitch(uiPreferences.navBarShowExplore(), AYMR.strings.tab_explore),
                navBarTabSwitch(uiPreferences.navBarShowHistory(), MR.strings.history),
                navBarTabSwitch(uiPreferences.navBarShowUpdates(), MR.strings.label_recent_updates),
                navBarTabSwitch(uiPreferences.navBarShowSources(), MR.strings.label_sources),
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.navigationTransitionMode(),
                    entries = mapOf(
                        NavTransitionMode.AUTO to stringResource(AYMR.strings.pref_navigation_transition_mode_auto),
                        NavTransitionMode.MODERN to
                            stringResource(AYMR.strings.pref_navigation_transition_mode_modern),
                        NavTransitionMode.LEGACY to
                            stringResource(AYMR.strings.pref_navigation_transition_mode_legacy),
                    ).toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_navigation_transition_mode),
                    subtitle = stringResource(AYMR.strings.pref_navigation_transition_mode_summary),
                ),
            ),
        )
    }

    @Composable
    private fun navBarTabSwitch(
        preference: PreferenceData<Boolean>,
        tabTitleRes: StringResource,
    ) = Preference.PreferenceItem.SwitchPreference(
        preference = preference,
        title = stringResource(AYMR.strings.pref_nav_bar_show_tab, stringResource(tabTitleRes)),
        subtitle = stringResource(AYMR.strings.pref_nav_bar_show_tab_summary),
    )

    @Composable
    private fun getExploreGroup(
        uiPreferences: UiPreferences,
        userProfilePreferences: UserProfilePreferences,
    ): Preference.PreferenceGroup {
        val navigator = LocalNavigator.currentOrThrow

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_explore),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.SwitchPreference(
                    preference = uiPreferences.disableHomeHeaderScrollHide(),
                    title = stringResource(AYMR.strings.pref_disable_home_header_scroll_hide),
                    subtitle = stringResource(AYMR.strings.pref_disable_home_header_scroll_hide_summary),
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(AYMR.strings.pref_customize_home_header_layout),
                    subtitle = stringResource(AYMR.strings.pref_customize_home_header_layout_summary),
                    onClick = { navigator.push(HomeHeaderLayoutEditorScreen()) },
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = userProfilePreferences.homeHubRecentCardMode(),
                    entries = resolveHomeHubRecentCardModeOptions()
                        .associate { it.key to stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_home_recent_card_mode),
                    subtitleProvider = { value, entries ->
                        stringResource(
                            AYMR.strings.pref_home_recent_card_mode_summary,
                            entries[value].orEmpty(),
                        )
                    },
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = userProfilePreferences.homeHeroCtaMode(),
                    entries = resolveHomeHeroCtaModeOptions()
                        .associate { it.key to stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(AYMR.strings.pref_home_hero_cta_mode),
                    subtitleProvider = { value, entries ->
                        stringResource(
                            AYMR.strings.pref_home_hero_cta_mode_summary,
                            entries[value].orEmpty(),
                        )
                    },
                ),
            ),
        )
    }

    @Composable
    private fun getGreetingGroup(userProfilePreferences: UserProfilePreferences): Preference.PreferenceGroup {
        val greetingFontSizePref = userProfilePreferences.greetingFontSize()
        val greetingFontSize by greetingFontSizePref.collectAsState()
        val greetingAlphaPref = userProfilePreferences.greetingAlpha()
        val greetingAlpha by greetingAlphaPref.collectAsState()
        val greetingColorPref = userProfilePreferences.greetingColor()
        val greetingColor by greetingColorPref.collectAsState()

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_greeting),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = userProfilePreferences.greetingFont(),
                    entries = mapOf(
                        "default" to stringResource(AYMR.strings.aurora_nickname_font_default),
                        "montserrat" to stringResource(AYMR.strings.aurora_nickname_font_montserrat),
                        "lora" to stringResource(AYMR.strings.aurora_nickname_font_lora),
                        "nunito" to stringResource(AYMR.strings.aurora_nickname_font_nunito),
                        "pt_serif" to stringResource(AYMR.strings.aurora_nickname_font_pt_serif),
                    ).toImmutableMap(),
                    title = stringResource(AYMR.strings.aurora_greeting_font),
                ),
                Preference.PreferenceItem.SliderPreference(
                    value = greetingFontSize.coerceIn(10, 26),
                    title = stringResource(AYMR.strings.aurora_greeting_font_size, greetingFontSize.toString()),
                    valueRange = 10..26,
                    steps = 15,
                    onValueChanged = {
                        greetingFontSizePref.set(it.coerceIn(10, 26))
                        true
                    },
                ),
                Preference.PreferenceItem.SliderPreference(
                    value = greetingAlpha.coerceIn(10, 100),
                    title = stringResource(AYMR.strings.aurora_greeting_alpha, "$greetingAlpha%"),
                    valueRange = 10..100,
                    steps = 89,
                    onValueChanged = {
                        greetingAlphaPref.set(it.coerceIn(10, 100))
                        true
                    },
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = greetingColorPref,
                    entries = mapOf(
                        "theme" to stringResource(AYMR.strings.aurora_nickname_color_theme),
                        "accent" to stringResource(AYMR.strings.aurora_nickname_color_accent),
                        "gold" to stringResource(AYMR.strings.aurora_nickname_color_gold),
                        "cyan" to stringResource(AYMR.strings.aurora_nickname_color_cyan),
                        "pink" to stringResource(AYMR.strings.aurora_nickname_color_pink),
                        "custom" to stringResource(AYMR.strings.aurora_nickname_color_custom),
                    ).toImmutableMap(),
                    title = stringResource(AYMR.strings.aurora_greeting_color),
                ),
                Preference.PreferenceItem.EditTextInfoPreference(
                    preference = userProfilePreferences.greetingCustomColorHex(),
                    dialogSubtitle = stringResource(AYMR.strings.aurora_greeting_custom_color_hint),
                    title = stringResource(AYMR.strings.aurora_greeting_custom_color),
                    enabled = greetingColor == "custom",
                    onValueChanged = { value ->
                        val compact = value.replace(" ", "")
                        val normalized = when {
                            compact.isEmpty() -> "#"
                            compact.startsWith("#") -> compact
                            else -> "#$compact"
                        }
                        userProfilePreferences.greetingCustomColorHex().set(normalized)
                        false
                    },
                ),
                Preference.PreferenceItem.ListPreference(
                    preference = userProfilePreferences.greetingDecoration(),
                    entries = mapOf(
                        "auto" to stringResource(AYMR.strings.aurora_greeting_decoration_auto),
                        "none" to stringResource(AYMR.strings.aurora_greeting_decoration_none),
                        "sparkle" to stringResource(AYMR.strings.aurora_greeting_decoration_sparkle),
                        "hearts" to stringResource(AYMR.strings.aurora_greeting_decoration_hearts),
                        "stars" to stringResource(AYMR.strings.aurora_greeting_decoration_stars),
                        "flowers" to stringResource(AYMR.strings.aurora_greeting_decoration_flowers),
                    ).toImmutableMap(),
                    title = stringResource(AYMR.strings.aurora_greeting_decoration),
                ),
                Preference.PreferenceItem.SwitchPreference(
                    preference = userProfilePreferences.greetingItalic(),
                    title = stringResource(AYMR.strings.aurora_greeting_italic),
                ),
            ),
        )
    }
}

internal fun resolveHomeHeroCtaModeOptions(): List<HomeHeroCtaMode> {
    return listOf(
        HomeHeroCtaMode.Aurora,
        HomeHeroCtaMode.Classic,
    )
}

internal fun resolveHomeHubRecentCardModeOptions(): List<HomeHubRecentCardMode> {
    return listOf(
        HomeHubRecentCardMode.Aurora,
        HomeHubRecentCardMode.Classic,
    )
}
