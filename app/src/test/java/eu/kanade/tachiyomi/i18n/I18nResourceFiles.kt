package eu.kanade.tachiyomi.i18n

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Reads the moko-resources string files of the i18n modules straight from the source tree. */
internal object I18nResourceFiles {

    val MODULES = listOf("i18n", "i18n-aniyomi")
    const val BASE_LOCALE = "base"

    data class Entry(val texts: List<String>, val translatable: Boolean)

    fun mokoDir(module: String): File = repoRoot().resolve(module).resolve("src/commonMain/moko-resources")

    fun locales(module: String): List<String> = mokoDir(module)
        .listFiles { file -> file.isDirectory && file.name != BASE_LOCALE }
        .orEmpty()
        .map { it.name }
        .sorted()

    /** `string:<name>` / `plurals:<name>` to the entry (one text per plural item). */
    fun load(module: String, locale: String): Map<String, Entry> {
        val localeDir = mokoDir(module).resolve(locale)
        val entries = mutableMapOf<String, Entry>()
        listOf("strings.xml", "plurals.xml")
            .map(localeDir::resolve)
            .filter(File::isFile)
            .forEach { file ->
                val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                document.elements("string").forEach { element ->
                    entries["string:${element.getAttribute("name")}"] =
                        Entry(listOf(element.textContent), element.isTranslatable())
                }
                document.elements("plurals").forEach { element ->
                    entries["plurals:${element.getAttribute("name")}"] = Entry(
                        texts = element.elements("item").map { it.textContent },
                        translatable = element.isTranslatable(),
                    )
                }
            }
        return entries
    }

    private fun Element.isTranslatable() = getAttribute("translatable") != "false"

    private fun org.w3c.dom.Document.elements(tag: String): List<Element> =
        getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun Element.elements(tag: String): List<Element> =
        getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun repoRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { it.resolve("settings.gradle.kts").isFile }
}
