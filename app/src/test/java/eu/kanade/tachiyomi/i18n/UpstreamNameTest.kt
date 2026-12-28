package eu.kanade.tachiyomi.i18n

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import org.junit.jupiter.api.Test

/**
 * The fork ships as mugen, so no string in any locale may call the app by its upstream name.
 *
 * Upstream syncs bring strings that say Tadami; this fails until they are rewritten.
 */
class UpstreamNameTest {

    @Test
    fun `strings call the app mugen, never by the upstream name`() {
        val leaks = I18nResourceFiles.MODULES.flatMap { module ->
            (listOf(I18nResourceFiles.BASE_LOCALE) + I18nResourceFiles.locales(module)).flatMap { locale ->
                I18nResourceFiles.load(module, locale)
                    .filterKeys { it !in UPSTREAM_CREDIT_KEYS }
                    .filterValues { entry -> entry.texts.any { UPSTREAM_NAME.containsMatchIn(it) } }
                    .keys
                    .map { "$module $locale $it" }
            }
        }

        withClue("Text(s) naming the upstream app instead of mugen:\n" + leaks.joinToString("\n")) {
            leaks.shouldBeEmpty()
        }
    }

    private companion object {
        val UPSTREAM_NAME = Regex("tadami", RegexOption.IGNORE_CASE)

        /** The credit to the upstream project on the About screen. */
        val UPSTREAM_CREDIT_KEYS = setOf("string:about_footer_tadami_name")
    }
}
