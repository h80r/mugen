package tachiyomi.domain.entries.manga.model

import eu.kanade.tachiyomi.source.model.SManga
import kotlin.math.roundToInt

private const val UNKNOWN_RATING = -1f
private const val MAX_SCORE = 100

/** Converts a source rating to the app's 0..1 scale, where -1 means unknown. */
fun SManga.Rating?.toDomainRating(): Float {
    if (this == null) return UNKNOWN_RATING
    return score.coerceIn(0, MAX_SCORE) / MAX_SCORE.toFloat()
}

/** Converts an app rating on the 0..1 scale to the source model; a negative rating is unknown. */
fun Float.toSourceRating(): SManga.Rating? {
    if (isNaN() || this < 0f) return null
    return SManga.Rating(score = (coerceAtMost(1f) * MAX_SCORE).roundToInt())
}
