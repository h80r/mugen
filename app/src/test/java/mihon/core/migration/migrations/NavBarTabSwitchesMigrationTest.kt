package mihon.core.migration.migrations

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.core.common.preference.InMemoryPreferenceStore.InMemoryPreference

class NavBarTabSwitchesMigrationTest {

    private data class Switches(
        val explore: Boolean,
        val history: Boolean,
        val updates: Boolean,
        val sources: Boolean,
    )

    private val defaults = Switches(explore = true, history = false, updates = false, sources = true)

    private fun migrate(savedNavStyle: String?): Switches {
        val legacy = InMemoryPreference("bottom_rail_nav_style", savedNavStyle, "")
        val explore = InMemoryPreference("nav_bar_show_explore", null, defaults.explore)
        val history = InMemoryPreference("nav_bar_show_history", null, defaults.history)
        val updates = InMemoryPreference("nav_bar_show_updates", null, defaults.updates)
        val sources = InMemoryPreference("nav_bar_show_sources", null, defaults.sources)

        migrateNavBarTabSwitches(legacy, explore, history, updates, sources)

        legacy.isSet() shouldBe false
        return Switches(explore.get(), history.get(), updates.get(), sources.get())
    }

    @Test
    fun `history moved to more keeps the other tabs on the bar`() {
        migrate("MOVE_HISTORY_TO_MORE") shouldBe
            Switches(explore = true, history = false, updates = true, sources = true)
    }

    @Test
    fun `updates moved to more keeps the other tabs on the bar`() {
        migrate("MOVE_UPDATES_TO_MORE") shouldBe
            Switches(explore = true, history = true, updates = false, sources = true)
    }

    @Test
    fun `browse moved to more keeps the other tabs on the bar`() {
        migrate("MOVE_BROWSE_TO_MORE") shouldBe
            Switches(explore = true, history = true, updates = true, sources = false)
    }

    @Test
    fun `library moved to more gets the new defaults`() {
        migrate("MOVE_MANGA_TO_MORE") shouldBe defaults
    }

    @Test
    fun `nothing saved gets the new defaults`() {
        migrate(null) shouldBe defaults
    }
}
