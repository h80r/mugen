package eu.kanade.presentation.more.settings.screen

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldBeUnique
import org.junit.jupiter.api.Test

/**
 * Safety net for the Mais and Settings reorganization. `settings/inventory.tsv` is the readable form of
 * `.specter/changes/reorganize-more-and-settings/inventory.md`: an option may move to another file, but it
 * may not disappear, be repeated or be added without the inventory saying so.
 */
class SettingsInventoryTest {

    private data class Entry(val id: String, val state: String, val signature: String, val newPlace: String)

    private val inventory = checkNotNull(javaClass.getResource("/settings/inventory.tsv")).readText().lines()
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .map { line -> line.split("\t").let { Entry(it[0], it[1], it[2], it[3]) } }

    @Test
    fun `inventory entries are well formed`() {
        inventory.map { it.id }.shouldBeUnique()
        inventory.filter { it.state !in setOf("keep", "drop", "gone") }.shouldBeEmpty()
        inventory.filter { it.state == "keep" && it.newPlace == "-" }.shouldBeEmpty()
    }

    @Test
    fun `every option in the code is in the inventory and none is lost or repeated`() {
        val inCode = SettingsSources.optionSignatures().groupingBy { it }.eachCount()
        val expected = inventory.filter { it.state != "gone" }.groupingBy { it.signature }.eachCount()

        val differences = (inCode.keys + expected.keys).sorted().mapNotNull { signature ->
            val found = inCode[signature] ?: 0
            val wanted = expected[signature] ?: 0
            val ids = inventory.filter { it.signature == signature }.map { it.id }
            "$signature: $found in the code, $wanted in the inventory $ids".takeIf { found != wanted }
        }

        differences.shouldBeEmpty()
    }

    @Test
    fun `every settings screen and tab is used somewhere`() {
        val orphans = (SettingsSources.screens + SettingsSources.tabs).filter { (screen, declaration) ->
            val mention = Regex("""\b$screen\b""")
            SettingsSources.mainFiles.none { (file, text) -> file != declaration && mention.containsMatchIn(text) }
        }.keys

        orphans.shouldBeEmpty()
    }

    @Test
    fun `every settings screen is in the search index or in a known gap`() {
        val indexed = settingsSearchRouteScreens().mapNotNull { it::class.simpleName }
            .toSet()
        val missing = SettingsSources.screens.keys
            .filterNot { it.endsWith("TabScreen") }
            .filterNot { it in indexed || it in notSearchable }

        withClue("Add these screens to the search") { missing.shouldBeEmpty() }
    }

    @Test
    fun `options are only built by files that declare a screen or a tab`() {
        val knownFiles = SettingsSources.screens.values + SettingsSources.tabs.values

        SettingsSources.filesWithOptions().filterNot { it in knownFiles }.map { it.name }.shouldBeEmpty()
    }

    /** Lists of other screens, and pages that only make sense coming from the screen that opens them. */
    private val notSearchable = setOf(
        "SettingsMainScreen",
        "SettingsSearchScreen",
        "AboutTextScreen",
        "OpenSourceLibraryLicenseScreen",
        "CodeEditScreen",
        "RestoreBackupScreen",
        "AnixartImportScreen",
        "BackupSchemaScreen",
        "WorkerInfoScreen",
    )
}
