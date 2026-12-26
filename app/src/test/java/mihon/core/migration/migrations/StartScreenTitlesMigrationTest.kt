package mihon.core.migration.migrations

import eu.kanade.domain.ui.model.LibraryStartMediaType
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.core.common.preference.InMemoryPreferenceStore.InMemoryPreference

class StartScreenTitlesMigrationTest {

    /** Returns the saved start screen (null when unset) and the resulting media type. */
    private fun migrate(savedStartScreen: String?): Pair<String?, LibraryStartMediaType> {
        val startScreen = InMemoryPreference("start_screen", savedStartScreen, "")
        val mediaType = InMemoryPreference<LibraryStartMediaType>(
            "library_start_media_type",
            null,
            LibraryStartMediaType.MANGA,
        )

        migrateStartScreenTitles(startScreen, mediaType)

        return startScreen.get().takeIf { startScreen.isSet() } to mediaType.get()
    }

    @Test
    fun `anime and manga become titles opening on that media type`() {
        migrate("ANIME") shouldBe ("TITLES" to LibraryStartMediaType.ANIME)
        migrate("MANGA") shouldBe ("TITLES" to LibraryStartMediaType.MANGA)
    }

    @Test
    fun `library becomes titles with the default media type`() {
        migrate("NOVEL") shouldBe ("TITLES" to LibraryStartMediaType.MANGA)
    }

    @Test
    fun `other saved start screens are kept`() {
        listOf("HOME", "UPDATES", "HISTORY", "BROWSE").forEach { saved ->
            migrate(saved) shouldBe (saved to LibraryStartMediaType.MANGA)
        }
    }

    @Test
    fun `nothing saved stays unset and follows the default`() {
        migrate(null) shouldBe (null to LibraryStartMediaType.MANGA)
    }
}
