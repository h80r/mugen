package eu.kanade.presentation.more.settings.screen

import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.tutorial.TutorialPreferences
import eu.kanade.domain.tutorial.model.TutorialMode
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.StartScreen
import eu.kanade.domain.ui.model.TabletUiMode
import eu.kanade.presentation.more.settings.Preference
import eu.kanade.presentation.more.settings.screen.appearance.AppLanguageScreen
import eu.kanade.presentation.tutorial.CoachTipRegistry
import eu.kanade.tachiyomi.ui.more.OnboardingScreen
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentList
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.HapticFeedbackMode
import tachiyomi.presentation.core.util.collectAsState
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.time.LocalDate

/** Language, how the app opens and the tips. */
object SettingsGeneralScreen : SearchableSettings {

    @ReadOnlyComposable
    @Composable
    override fun getTitleRes() = AYMR.strings.settings_language_and_general

    @Composable
    override fun getPreferences(): List<Preference> {
        val uiPreferences = remember { Injekt.get<UiPreferences>() }
        val tutorialPreferences = remember { Injekt.get<TutorialPreferences>() }

        return listOf(
            getAppInterfaceGroup(uiPreferences = uiPreferences),
            getGeneralGroup(uiPreferences = uiPreferences),
            getTutorialGroup(tutorialPreferences = tutorialPreferences),
        )
    }

    @Composable
    private fun getAppInterfaceGroup(
        uiPreferences: UiPreferences,
    ): Preference.PreferenceGroup {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow

        val now = remember { LocalDate.now() }
        val dateFormat by uiPreferences.dateFormat().collectAsState()
        val formattedNow = remember(dateFormat) {
            UiPreferences.dateFormat(dateFormat).format(now)
        }

        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.pref_category_app_interface),
            preferenceItems = buildList {
                add(
                    Preference.PreferenceItem.TextPreference(
                        title = stringResource(MR.strings.pref_app_language),
                        onClick = { navigator.push(AppLanguageScreen()) },
                    ),
                )
                add(
                    Preference.PreferenceItem.ListPreference(
                        preference = uiPreferences.tabletUiMode(),
                        entries = TabletUiMode.entries
                            .associateWith { stringResource(it.titleRes) }
                            .toImmutableMap(),
                        title = stringResource(MR.strings.pref_tablet_ui_mode),
                        onValueChanged = {
                            context.toast(MR.strings.requires_app_restart)
                            true
                        },
                    ),
                )
                add(
                    Preference.PreferenceItem.ListPreference(
                        preference = uiPreferences.startScreen(),
                        entries = StartScreen.entries
                            .associateWith { stringResource(it.titleRes) }
                            .toImmutableMap(),
                        title = stringResource(AYMR.strings.pref_start_screen),
                        onValueChanged = {
                            context.toast(MR.strings.requires_app_restart)
                            true
                        },
                    ),
                )
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = uiPreferences.showLaunchResumeCard(),
                        title = stringResource(AYMR.strings.pref_launch_resume_card),
                        subtitle = stringResource(AYMR.strings.pref_launch_resume_card_summary),
                    ),
                )
                add(
                    Preference.PreferenceItem.ListPreference(
                        preference = uiPreferences.dateFormat(),
                        entries = DateFormats
                            .associateWith {
                                val formattedDate = UiPreferences.dateFormat(it).format(now)
                                "${it.ifEmpty { stringResource(MR.strings.label_default) }} ($formattedDate)"
                            }
                            .toImmutableMap(),
                        title = stringResource(MR.strings.pref_date_format),
                    ),
                )
                add(
                    Preference.PreferenceItem.SwitchPreference(
                        preference = uiPreferences.relativeTime(),
                        title = stringResource(MR.strings.pref_relative_format),
                        subtitle = stringResource(
                            MR.strings.pref_relative_format_summary,
                            stringResource(MR.strings.relative_time_today),
                            formattedNow,
                        ),
                    ),
                )
            }.toPersistentList(),
        )
    }

    @Composable
    private fun getGeneralGroup(uiPreferences: UiPreferences): Preference.PreferenceGroup {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow

        return Preference.PreferenceGroup(
            title = stringResource(MR.strings.pref_category_general),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = uiPreferences.hapticFeedbackMode(),
                    entries = HapticFeedbackMode.entries
                        .associateWith { stringResource(it.titleRes) }
                        .toImmutableMap(),
                    title = stringResource(MR.strings.pref_haptic_feedback),
                    subtitle = stringResource(MR.strings.pref_haptic_feedback_summary),
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.pref_manage_notifications),
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.pref_onboarding_guide),
                    onClick = { navigator.push(OnboardingScreen()) },
                ),
            ),
        )
    }

    @Composable
    private fun getTutorialGroup(
        tutorialPreferences: TutorialPreferences,
    ): Preference.PreferenceGroup {
        return Preference.PreferenceGroup(
            title = stringResource(AYMR.strings.settings_group_tips),
            preferenceItems = persistentListOf(
                Preference.PreferenceItem.ListPreference(
                    preference = tutorialPreferences.tutorialMode(),
                    entries = persistentMapOf(
                        TutorialMode.GUIDED to stringResource(MR.strings.onboarding_experience_beginner),
                        TutorialMode.OFF to stringResource(MR.strings.onboarding_experience_expert),
                    ),
                    title = stringResource(MR.strings.pref_tutorial_mode),
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.pref_tutorial_restart_tour),
                    onClick = {
                        // Replay the welcome tour: forget tour completion + tour ids.
                        tutorialPreferences.tourCompleted().set(false)
                        val tourIds = CoachTipRegistry.tour.map { it.id }.toSet()
                        tutorialPreferences.shownTips().set(
                            tutorialPreferences.shownTips().get() - tourIds,
                        )
                    },
                ),
                Preference.PreferenceItem.TextPreference(
                    title = stringResource(MR.strings.pref_tutorial_reset_tips),
                    onClick = {
                        // Reset every coach mark.
                        tutorialPreferences.shownTips().set(emptySet())
                        tutorialPreferences.tourCompleted().set(false)
                    },
                ),
            ),
        )
    }
}

private val DateFormats = listOf(
    "", // Default
    "MM/dd/yy",
    "dd/MM/yy",
    "yyyy-MM-dd",
    "dd MMM yyyy",
    "MMM dd, yyyy",
)
