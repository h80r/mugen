package eu.kanade.tachiyomi.data.backup.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

/**
 * Media type of a single flattened entry of a sister app compatible export.
 */
@Serializable
enum class MugenMediaType {
    MANGA,
    NOVEL,
    ANIME,
}

/**
 * Type hint for one flattened entry.
 *
 * The key is the pair (sourceId, url), never sourceId alone: a manga and a novel are allowed to
 * share a source id, and only the url separates them.
 */
@Serializable
data class MugenMediaTypeHint(
    @ProtoNumber(1) val sourceId: Long,
    @ProtoNumber(2) val url: String,
    @ProtoNumber(3) val mediaType: MugenMediaType,
)

/**
 * Vendor extension carried by a mugen sister app compatible backup.
 *
 * It lives at top level field 20000 of MihonBackup. A strict Mihon decoder does not declare that
 * field, so it skips it and keeps reading field 1 as usual: the export stays wire compatible while
 * mugen can still recover the original media type of every flattened entry without consulting the
 * installed extensions.
 */
@Serializable
data class MugenSisterManifest(
    @ProtoNumber(1) val signature: String = SIGNATURE,
    @ProtoNumber(2) val version: Int = VERSION,
    @ProtoNumber(3) val entries: List<MugenMediaTypeHint> = emptyList(),
) {
    /**
     * A manifest is only trusted when it decodes with the expected signature and a version this
     * build understands. A bare field number is not proof of anything.
     *
     * ProtoBuf skips default values, so exports normally carry no signature at all and decode with
     * [SIGNATURE]. [LEGACY_SIGNATURE] is accepted for files that do spell it out.
     */
    val isValid: Boolean
        get() = signature in READABLE_SIGNATURES && version in 1..VERSION

    /**
     * Hints keyed by the pair (sourceId, url).
     *
     * Returns null when the manifest is self-inconsistent: duplicated keys carrying different media
     * types, or blank urls. A corrupt manifest is a validation error, never a reason to guess.
     */
    fun hintsByKey(): Map<Pair<Long, String>, MugenMediaType>? {
        val hints = mutableMapOf<Pair<Long, String>, MugenMediaType>()
        entries.forEach { hint ->
            if (hint.url.isBlank()) return null
            val key = hint.sourceId to hint.url
            val existing = hints[key]
            if (existing != null && existing != hint.mediaType) return null
            hints[key] = hint.mediaType
        }
        return hints
    }

    companion object {
        const val SIGNATURE = "MUGEN_SISTER"

        /** Signature used by the Tadami app and by mugen before v0.72.81. Read, never written. */
        const val LEGACY_SIGNATURE = "TADAMI_SISTER"

        private val READABLE_SIGNATURES = setOf(SIGNATURE, LEGACY_SIGNATURE)

        const val VERSION = 1

        /** Top level protobuf field used to carry the manifest inside a Mihon shaped payload. */
        const val PROTO_FIELD = 20000
    }
}
