package eu.kanade.tachiyomi.ui.libraryUpdateError

import eu.kanade.tachiyomi.data.library.updateerror.LibraryUpdateErrorMedia.Anime
import eu.kanade.tachiyomi.data.library.updateerror.LibraryUpdateErrorMedia.Manga
import eu.kanade.tachiyomi.data.library.updateerror.LibraryUpdateErrorMedia.Novel
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class InitialLibraryUpdateErrorTabTest {

    @Test
    fun `opens where the errors are when the last tab has none`() {
        initialLibraryUpdateErrorTab(lastSelected = Novel, withErrors = setOf(Manga)) shouldBe Manga
    }

    @Test
    fun `keeps the last tab when it has errors, or when nothing has`() {
        initialLibraryUpdateErrorTab(lastSelected = Novel, withErrors = setOf(Anime, Novel)) shouldBe Novel
        initialLibraryUpdateErrorTab(lastSelected = Novel, withErrors = emptySet()) shouldBe Novel
    }
}
