package eu.kanade.tachiyomi.i18n

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import org.junit.jupiter.api.Test

/**
 * pt-BR is the fork's primary language, so it must translate every translatable base string.
 *
 * A key missing from pt-BR silently falls back to English on screen. Upstream syncs bring new
 * English strings, so this fails until their pt-BR translations are added alongside them.
 */
class PortugueseTranslationCoverageTest {

    @Test
    fun `pt-BR translates every translatable base string`() {
        val missing = I18nResourceFiles.MODULES.flatMap { module ->
            val translated = I18nResourceFiles.load(module, PT_BR).keys
            I18nResourceFiles.load(module, I18nResourceFiles.BASE_LOCALE)
                .filterValues { it.translatable }
                .keys
                .filterNot { it in translated }
                .map { "$module $it" }
        }

        withClue("${missing.size} base key(s) missing from $PT_BR:\n" + missing.joinToString("\n")) {
            missing.shouldBeEmpty()
        }
    }

    @Test
    fun `pt-BR has no keys that are missing or untranslatable in the base`() {
        val orphans = I18nResourceFiles.MODULES.flatMap { module ->
            val base = I18nResourceFiles.load(module, I18nResourceFiles.BASE_LOCALE)
            I18nResourceFiles.load(module, PT_BR).keys
                .filter { key -> base[key]?.translatable != true }
                .map { "$module $it" }
        }

        withClue("$PT_BR key(s) with no translatable base string:\n" + orphans.joinToString("\n")) {
            orphans.shouldBeEmpty()
        }
    }

    /** The fork ships as mugen; the upstream name must not leak into its primary language. */
    @Test
    fun `pt-BR calls the app mugen, never by the upstream name`() {
        val leaks = I18nResourceFiles.MODULES.flatMap { module ->
            I18nResourceFiles.load(module, PT_BR)
                .filterValues { entry -> entry.texts.any { UPSTREAM_NAME.containsMatchIn(it) } }
                .keys
                .map { "$module $it" }
        }

        withClue("$PT_BR text(s) naming the upstream app instead of mugen:\n" + leaks.joinToString("\n")) {
            leaks.shouldBeEmpty()
        }
    }

    private companion object {
        const val PT_BR = "pt-rBR"
        val UPSTREAM_NAME = Regex("tadami", RegexOption.IGNORE_CASE)
    }
}
