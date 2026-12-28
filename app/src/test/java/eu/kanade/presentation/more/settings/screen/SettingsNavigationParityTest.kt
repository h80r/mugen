package eu.kanade.presentation.more.settings.screen

import eu.kanade.tachiyomi.ui.category.CategoryOptionsScreen
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldBeUnique
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SettingsNavigationParityTest {

    @Test
    fun `settings root has the six cards and none is empty`() {
        SettingsCard.entries.map { it.name } shouldContainExactly listOf(
            "ReadAndWatch",
            "Library",
            "Appearance",
            "SourcesAndAccounts",
            "Data",
            "App",
        )
        SettingsCard.entries.filter { it.items.isEmpty() }.shouldBeEmpty()
    }

    @Test
    fun `every screen is on exactly one card`() {
        val items = SettingsCard.entries.flatMap { it.items }

        items.map { it.key }.shouldBeUnique()
        items.map { it.screen::class }.shouldBeUnique()
    }

    @Test
    fun `a screen is traced back to its card`() {
        SettingsCard.of(SettingsTrackingScreen) shouldBe SettingsCard.SourcesAndAccounts
        SettingsCard.of(SettingsBackupScreen) shouldBe SettingsCard.Data
        SettingsCard.of(SettingsSearchScreen()) shouldBe null
    }

    @Test
    fun `search covers every card item and every tab`() {
        val routes = settingsSearchRouteScreens()
        val screens = SettingsCard.entries.flatMap { it.items }.map { it.screen }

        screens.filterNot { it in routes }.shouldBeEmpty()
        screens.filterIsInstance<TabbedSettings>().forEach { screen ->
            routes.filterIsInstance<SettingsTabScreen>().filter { it.settings == screen }.map { it.tab } shouldBe
                screen.tabs().indices.toList()
        }
    }

    @Test
    fun `a tab opened by the search belongs to the card of its screen`() {
        SettingsCard.of(SettingsTabScreen(SettingsNovelReaderScreen, tab = 1)) shouldBe SettingsCard.ReadAndWatch
        SettingsCard.of(CategoryOptionsScreen) shouldBe SettingsCard.Library
    }

    @Test
    fun `search ignores case and accents`() {
        normalizeForSearch(" Histórico ") shouldBe "historico"
        normalizeForSearch("ATUALIZAÇÕES") shouldBe normalizeForSearch("atualizacoes")
    }
}
