package eu.kanade.presentation.entries.novel

import tachiyomi.domain.items.novelchapter.model.NovelChapter

fun novelChapterDateText(
    chapter: NovelChapter,
    parsedDateText: String?,
): String? {
    return when {
        !parsedDateText.isNullOrBlank() -> parsedDateText
        // Chapters saved before JSON nulls were read as missing still hold them as text
        chapter.dateUploadRaw == "null" -> null
        !chapter.dateUploadRaw.isNullOrBlank() -> chapter.dateUploadRaw
        else -> null
    }
}
