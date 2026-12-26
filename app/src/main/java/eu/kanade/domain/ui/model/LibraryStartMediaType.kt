package eu.kanade.domain.ui.model

import dev.icerock.moko.resources.StringResource
import tachiyomi.i18n.aniyomi.AYMR

/** Media type the library opens on when the app starts. */
enum class LibraryStartMediaType(val titleRes: StringResource) {
    LAST_SEEN(AYMR.strings.pref_library_start_media_type_last_seen),
    ANIME(AYMR.strings.label_anime),
    MANGA(AYMR.strings.label_manga),
    NOVEL(AYMR.strings.label_novel),
}
