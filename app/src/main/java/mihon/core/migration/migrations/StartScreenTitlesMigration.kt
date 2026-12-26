package mihon.core.migration.migrations

import eu.kanade.domain.ui.UiPreferences
import eu.kanade.domain.ui.model.LibraryStartMediaType
import mihon.core.migration.Migration
import mihon.core.migration.MigrationContext
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore

/**
 * Merges the Anime, Manga and Library start screens into Titles. The first two also become the
 * media type the library opens on.
 */
class StartScreenTitlesMigration : Migration {
    override val version = 388f

    override suspend fun invoke(migrationContext: MigrationContext): Boolean {
        val preferenceStore = migrationContext.get<PreferenceStore>() ?: return false
        val uiPreferences = migrationContext.get<UiPreferences>() ?: return false

        migrateStartScreenTitles(
            startScreenPref = preferenceStore.getString("start_screen", ""),
            startMediaTypePref = uiPreferences.libraryStartMediaType(),
        )
        return true
    }
}

internal fun migrateStartScreenTitles(
    startScreenPref: Preference<String>,
    startMediaTypePref: Preference<LibraryStartMediaType>,
) {
    when (startScreenPref.get()) {
        "ANIME" -> startMediaTypePref.set(LibraryStartMediaType.ANIME)
        "MANGA" -> startMediaTypePref.set(LibraryStartMediaType.MANGA)
        // The option labelled "Library"
        "NOVEL" -> Unit
        else -> return
    }
    startScreenPref.set("TITLES")
}
