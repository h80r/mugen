package eu.kanade.tachiyomi.data.suggestions

import eu.kanade.tachiyomi.ui.reader.novel.translation.GoogleTranslationService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException

class MultilingualQueryHelperTest {

    private val service = mockk<GoogleTranslationService>()

    @Test
    fun `containsCyrillic should detect Cyrillic characters`() {
        assertTrue(MultilingualQueryHelper.containsCyrillic("Цукаса Фусими"))
        assertTrue(MultilingualQueryHelper.containsCyrillic("Атака Титанов"))
        assertFalse(MultilingualQueryHelper.containsCyrillic("Tsukasa Fushimi"))
    }

    @Test
    fun `containsLatin should detect Latin characters`() {
        assertTrue(MultilingualQueryHelper.containsLatin("Tsukasa Fushimi"))
        assertTrue(MultilingualQueryHelper.containsLatin("Attack on Titan"))
        assertFalse(MultilingualQueryHelper.containsLatin("Цукаса Фусими"))
    }

    @Test
    fun `getGenreTranslations should translate bidirectionally`() {
        // English to Russian
        val translations1 = MultilingualQueryHelper.getGenreTranslations("action")
        assertTrue(translations1.contains("боевик"))
        assertTrue(translations1.contains("экшен"))

        // Russian to English
        val translations2 = MultilingualQueryHelper.getGenreTranslations("боевые искусства")
        assertTrue(translations2.contains("martial arts"))

        val translations3 = MultilingualQueryHelper.getGenreTranslations("Приключения")
        assertTrue(translations3.contains("adventure"))

        val translations4 = MultilingualQueryHelper.getGenreTranslations("milf")
        assertTrue(translations4.contains("милфы"))
    }

    @Test
    fun `getMultilingualVariants returns translated queries when translation succeeds`() = runTest {
        coEvery { service.translateSingle("Мастер Меча Онлайн", "auto", "en") } returns "Sword Art Online"

        val variants = MultilingualQueryHelper.getMultilingualVariants("Мастер Меча Онлайн", service)
        assertEquals(listOf("Мастер Меча Онлайн", "Sword Art Online"), variants)
    }

    @Test
    fun `getMultilingualVariants gracefully returns original query on translation failure`() = runTest {
        coEvery { service.translateSingle(any(), any(), any()) } throws IOException("Network Error")

        val variants = MultilingualQueryHelper.getMultilingualVariants("Solo Leveling", service)
        assertEquals(listOf("Solo Leveling"), variants)
    }
}
