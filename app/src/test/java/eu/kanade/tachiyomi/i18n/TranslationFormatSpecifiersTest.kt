package eu.kanade.tachiyomi.i18n

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import org.junit.jupiter.api.Test

/**
 * Guards against translations whose format specifiers don't match the base (English) string.
 *
 * `String.format` throws at runtime when a translation asks for a different type than the code
 * passes (e.g. `%d` where the base says `%s`), or references an argument that doesn't exist.
 * Lint and the build can't see this: it only crashes when the screen renders in that locale.
 *
 * Only strings whose base text has format arguments are checked, because Android formats a
 * string only when arguments are passed; a literal `%` in an argument-less string is harmless.
 */
class TranslationFormatSpecifiersTest {

    @Test
    fun `translations use format specifiers compatible with the base strings`() {
        val problems = I18nResourceFiles.MODULES.flatMap(::checkModule)

        withClue(problems.joinToString(separator = "\n", prefix = "\n")) {
            problems.shouldBeEmpty()
        }
    }

    @Test
    fun `format specifier check catches the known bad patterns`() {
        val base = parseFormat("Chapter %s")
        compare(base, "Capítulo %d").shouldNotBeEmpty()
        compare(base, "Capítulo %1\$s %2\$s").shouldNotBeEmpty()
        compare(parseFormat("%1\$d of %2\$s"), "50% de %s").shouldNotBeEmpty()

        compare(base, "Capítulo %s").shouldBeEmpty()
        compare(base, "Capítulo %1\$s").shouldBeEmpty()
        compare(parseFormat("%d items"), "%s itens").shouldBeEmpty()
        compare(parseFormat("%1\$s by %2\$s"), "%2\$s: %1\$s").shouldBeEmpty()
        compare(parseFormat("%d%% done"), "%d%% concluído").shouldBeEmpty()
    }

    private fun checkModule(module: String): List<String> {
        val base = I18nResourceFiles.load(module, I18nResourceFiles.BASE_LOCALE).mapValues { it.value.texts }
        val problems = mutableListOf<String>()

        base.forEach { (key, texts) ->
            texts.forEach { text ->
                val spec = parseFormat(text)
                if (spec.args.isNotEmpty() && spec.invalid.isNotEmpty()) {
                    problems += "$module/base $key: " +
                        "invalid specifier(s) ${spec.invalid} in \"$text\""
                }
            }
        }

        for (locale in I18nResourceFiles.locales(module)) {
            val translated = I18nResourceFiles.load(module, locale)
            for ((key, entry) in translated) {
                val baseTexts = base[key] ?: continue
                val baseSpec = baseTexts.map(::parseFormat).reduce(FormatSpec::merge)
                if (baseSpec.args.isEmpty()) continue
                for (text in entry.texts) {
                    compare(baseSpec, text).forEach { problem ->
                        problems += "$module/$locale " +
                            "$key: $problem in \"$text\""
                    }
                }
            }
        }
        return problems
    }

    private data class FormatSpec(
        /** Argument index (1-based) to the conversions used for it. */
        val args: Map<Int, Set<Char>>,
        val invalid: List<String>,
    ) {
        fun merge(other: FormatSpec) = FormatSpec(
            args = (args.keys + other.args.keys).associateWith { args[it].orEmpty() + other.args[it].orEmpty() },
            invalid = invalid + other.invalid,
        )
    }

    private fun compare(base: FormatSpec, text: String): List<String> {
        val spec = parseFormat(text)
        val problems = mutableListOf<String>()
        if (spec.invalid.isNotEmpty()) problems += "invalid specifier(s) ${spec.invalid}"
        for ((index, conversions) in spec.args) {
            val baseConversions = base.args[index]
            if (baseConversions == null) {
                problems += "argument $index doesn't exist in the base string"
                continue
            }
            conversions
                .filterNot { conversion -> isCompatible(conversion, baseConversions) }
                .forEach { conversion ->
                    problems += "%$conversion for argument $index, base uses " +
                        baseConversions.joinToString { "%$it" }
                }
        }
        return problems
    }

    private fun isCompatible(conversion: Char, baseConversions: Set<Char>): Boolean {
        // %s, %b and %h accept any argument type, so they're always safe in a translation.
        if (conversion.lowercaseChar() in ANY_TYPE) return true
        val category = category(conversion)
        return baseConversions.all { category(it) == category }
    }

    private fun category(conversion: Char): Char = when (conversion.lowercaseChar()) {
        'd', 'o', 'x' -> 'd'
        'e', 'f', 'g', 'a' -> 'f'
        'c' -> 'c'
        't' -> 't'
        else -> 's'
    }

    private fun parseFormat(text: String): FormatSpec {
        val args = mutableMapOf<Int, MutableSet<Char>>()
        val invalid = mutableListOf<String>()
        var ordinary = 0
        var previous = 0
        var i = 0
        while (i < text.length) {
            if (text[i] != '%') {
                i++
                continue
            }
            val match = SPECIFIER.find(text, i)?.takeIf { it.range.first == i }
            if (match == null) {
                invalid += text.substring(i, minOf(i + 3, text.length))
                i++
                continue
            }
            val (explicitIndex, flags, _, _, conversionText) = match.destructured
            val conversion = conversionText.first()
            if (conversion != '%' && conversion != 'n') {
                val index = when {
                    explicitIndex.isNotEmpty() -> explicitIndex.dropLast(1).toInt()
                    '<' in flags -> previous
                    else -> ++ordinary
                }
                previous = index
                args.getOrPut(index) { mutableSetOf() } += conversion
            }
            i = match.range.last + 1
        }
        return FormatSpec(args, invalid)
    }

    private companion object {
        val ANY_TYPE = setOf('s', 'b', 'h')

        /**
         * `%[index$][flags][width][.precision]conversion`, as in java.util.Formatter, minus the
         * space flag: in prose, "50% of" would otherwise read as the octal specifier `% o`.
         */
        val SPECIFIER = Regex("""%(\d+\$)?([-#+0,(<]*)(\d+)?(\.\d+)?([bBhHsScCdoxXeEfgGaA%n]|[tT][a-zA-Z])""")
    }
}
