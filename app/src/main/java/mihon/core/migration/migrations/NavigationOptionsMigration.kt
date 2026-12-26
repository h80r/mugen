package mihon.core.migration.migrations

import android.app.Application
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import mihon.core.migration.Migration
import mihon.core.migration.MigrationContext
import tachiyomi.core.common.preference.PreferenceStore

class NavigationOptionsMigration : Migration {
    override val version = 120f

    // Bring back navigation options
    override suspend fun invoke(migrationContext: MigrationContext): Boolean {
        val context = migrationContext.get<Application>() ?: return false
        val preferenceStore = migrationContext.get<PreferenceStore>() ?: return false
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)

        val bottomNavStyle = preferenceStore.getInt("bottom_nav_style", 0)

        val isDefaultTabManga = preferenceStore.getBoolean("default_home_tab_library", false)
        prefs.edit {
            remove("bottom_nav_style")
            remove("default_home_tab_library")

            val startScreen = if (isDefaultTabManga.get()) "MANGA" else "ANIME"
            val navStyle = when (bottomNavStyle.get()) {
                0 -> "MOVE_HISTORY_TO_MORE"
                1 -> "MOVE_UPDATES_TO_MORE"
                else -> "MOVE_MANGA_TO_MORE"
            }

            // Read back by StartScreenTitlesMigration
            preferenceStore.getString("start_screen", "").set(startScreen)
            // Read back by NavBarTabSwitchesMigration
            preferenceStore.getString("bottom_rail_nav_style", "").set(navStyle)
        }

        return true
    }
}
