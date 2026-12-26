package eu.kanade.presentation.more.settings.screen

import eu.kanade.tachiyomi.data.discovery.GenreOntology
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DiscoveryGenreLabelsTest {

    @Test
    fun `every canonical genre has a translated label`() {
        discoveryGenreLabels.keys shouldBe GenreOntology.displayNames.keys
    }
}
