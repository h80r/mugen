package eu.kanade.presentation.more.settings.screen

import java.io.File

/** Reads the Settings sources, so tests can compare them with the approved inventory. */
internal object SettingsSources {

    private val mainRoot: File = listOf("app/src/main/java", "src/main/java").map(::File).first { it.isDirectory }
    private val settingsRoot = File(mainRoot, "eu/kanade/presentation/more/settings")

    private val optionCall = Regex("""Preference\.PreferenceItem\.(\w+)\(""")
    private val screenDeclaration = Regex(
        """^(?:internal |private |data )*(?:class|object) (\w+Screen)\b""",
        RegexOption.MULTILINE,
    )

    private val tabDeclaration = Regex("""^internal object (\w+Tab) : SettingsTab\b""", RegexOption.MULTILINE)

    /** Every main source file, without its import lines. */
    val mainFiles: Map<File, String> by lazy {
        mainRoot.walk().filter { it.extension == "kt" }
            .associateWith { file -> file.readLines().filterNot { it.startsWith("import ") }.joinToString("\n") }
    }

    private val settingsFiles by lazy { mainFiles.filterKeys { it.startsWith(settingsRoot) } }

    /** Settings screens and the file that declares each one. */
    val screens: Map<String, File> by lazy {
        settingsFiles.flatMap { (file, text) ->
            screenDeclaration.findAll(text).map { it.groupValues[1] to file }
        }.toMap()
    }

    /** Tabs of a screen that live in their own file. */
    val tabs: Map<String, File> by lazy {
        settingsFiles.flatMap { (file, text) ->
            tabDeclaration.findAll(text).map { it.groupValues[1] to file }
        }.toMap()
    }

    /** One signature per option built in the code: its kind plus the string resource of its title. */
    fun optionSignatures(): List<String> = settingsFiles.values.flatMap { text ->
        optionCall.findAll(text).map { call ->
            val body = text.substring(call.range.last + 1, closingIndex(text, call.range.last))
            signature(call.groupValues[1], body)
        }
    }

    /** Settings files that build at least one option. */
    fun filesWithOptions(): Set<File> = settingsFiles.filterValues(optionCall::containsMatchIn).keys

    internal fun signature(kind: String, body: String): String {
        val arguments = splitArguments(body)
        val title = arguments.firstNotNullOfOrNull { Regex("""^title\s*=(?!=)\s*(.*)""", dotAll).find(it) }
            ?.groupValues?.get(1)
            ?: arguments.first().takeIf { kind == "InfoPreference" && !named.containsMatchIn(it) }
        val name = if (title.isNullOrBlank()) {
            body.replace(whitespace, "").take(60)
        } else {
            Regex("""\b(?:strings|plurals)\.(\w+)""").findAll(title).map { it.groupValues[1] }.distinct().toList()
                .takeIf { it.isNotEmpty() }?.joinToString(",")
                ?: title.replace(whitespace, "")
        }
        return "$kind:$name"
    }

    private val dotAll = RegexOption.DOT_MATCHES_ALL
    private val named = Regex("""^\w+\s*=(?!=)""")
    private val whitespace = Regex("""\s+""")

    private fun closingIndex(text: String, open: Int): Int {
        var depth = 0
        scan(text, open) { index, char ->
            if (char in "([{") depth++
            if (char in ")]}" && --depth == 0) return index
        }
        error("Unbalanced call at $open")
    }

    private fun splitArguments(body: String): List<String> {
        val parts = mutableListOf(StringBuilder())
        var depth = 0
        scan(body, 0) { _, char ->
            if (char in "([{") depth++
            if (char in ")]}") depth--
            if (char == ',' && depth == 0) parts += StringBuilder() else parts.last().append(char)
        }
        return parts.map { it.toString().trim() }
    }

    /** Visits the code characters, handing over string contents without letting brackets in them count. */
    private inline fun scan(text: String, from: Int, visit: (Int, Char) -> Unit) {
        var index = from
        while (index < text.length) {
            when {
                text.startsWith("//", index) ->
                    index = text.indexOf('\n', index).let { if (it < 0) text.length else it }
                text[index] == '"' -> {
                    visit(index, '"')
                    index++
                    while (text[index] != '"') {
                        if (text[index] == '\\') index++
                        if (text[index] !in "([{)]},") visit(index, text[index])
                        index++
                    }
                    visit(index, '"')
                    index++
                }
                else -> {
                    visit(index, text[index])
                    index++
                }
            }
        }
    }
}
