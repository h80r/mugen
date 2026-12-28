package eu.kanade.tachiyomi.i18n

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import org.junit.jupiter.api.Test

/**
 * Android shows the `i18n` copy of a key that both modules define, whichever one the code asks for.
 *
 * A different text in `i18n-aniyomi` therefore never reaches the screen, and nothing says so.
 */
class RepeatedKeysTest {

    @Test
    fun `a key defined in both modules has the same text in both`() {
        val different = listOf(I18nResourceFiles.BASE_LOCALE, "pt-rBR").flatMap { locale ->
            val (first, second) = I18nResourceFiles.MODULES.map { I18nResourceFiles.load(it, locale) }
            first.keys.intersect(second.keys)
                // To be removed by the change `remove-achievement-residue`
                .filterNot { it.startsWith("string:achievement_") }
                .filter { first.getValue(it).texts != second.getValue(it).texts }
                .map { "$locale $it" }
        }

        withClue("Repeated key(s) with different texts:\n" + different.joinToString("\n")) {
            different.shouldBeEmpty()
        }
    }
}
