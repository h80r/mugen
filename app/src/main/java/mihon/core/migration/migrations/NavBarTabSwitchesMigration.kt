package mihon.core.migration.migrations

import eu.kanade.domain.ui.UiPreferences
import mihon.core.migration.Migration
import mihon.core.migration.MigrationContext
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

/**
 * Turns the old single "tab moved to More" choice into one switch per optional tab.
 *
 * Only an explicitly saved choice is carried over; everyone else gets the new default bar.
 */
class NavBarTabSwitchesMigration : Migration {
    override val version = 385f

    override suspend fun invoke(migrationContext: MigrationContext): Boolean {
        val preferenceStore = migrationContext.get<PreferenceStore>() ?: return false
        val uiPreferences = migrationContext.get<UiPreferences>() ?: return false

        migrateNavBarTabSwitches(
            legacyNavStylePref = preferenceStore.getString("bottom_rail_nav_style", ""),
            showExplorePref = uiPreferences.navBarShowExplore(),
            showHistoryPref = uiPreferences.navBarShowHistory(),
            showUpdatesPref = uiPreferences.navBarShowUpdates(),
            showSourcesPref = uiPreferences.navBarShowSources(),
        )
        return true
    }
}

internal fun migrateNavBarTabSwitches(
    legacyNavStylePref: Preference<String>,
    showExplorePref: Preference<Boolean>,
    showHistoryPref: Preference<Boolean>,
    showUpdatesPref: Preference<Boolean>,
    showSourcesPref: Preference<Boolean>,
) {
    val movedToMore = when (legacyNavStylePref.get()) {
        "MOVE_HISTORY_TO_MORE" -> showHistoryPref
        "MOVE_UPDATES_TO_MORE" -> showUpdatesPref
        "MOVE_BROWSE_TO_MORE" -> showSourcesPref
        // MOVE_MANGA_TO_MORE hid the library, which is now always on the bar: use the defaults.
        else -> null
    }
    legacyNavStylePref.delete()
    if (movedToMore == null) return

    listOf(showExplorePref, showHistoryPref, showUpdatesPref, showSourcesPref).forEach { pref ->
        pref.set(pref !== movedToMore)
    }
}
