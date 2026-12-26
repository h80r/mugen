package eu.kanade.tachiyomi.ui.home.resume

/** A chapter or episode, reduced to what decides whether it can be resumed. */
internal data class ResumeItem(
    val id: Long,
    val name: String,
    /** Null when the source gave no usable number. */
    val number: Double?,
    val isFinished: Boolean,
    val scanlator: String? = null,
    /** Hidden by the title's scanlator filter: never offered as the next one. */
    val isFilteredOut: Boolean = false,
)

internal enum class ResumeAction {
    CONTINUE,
    START,
}

internal data class ResumeTarget(
    val item: ResumeItem,
    val action: ResumeAction,
)

/**
 * Decides what the launch card offers: the last item seen while it is unfinished, otherwise the
 * next unfinished one after it, or null when there is nothing left (or the item no longer exists).
 *
 * @param items every item of the title, in reading order.
 */
internal fun resolveResumeTarget(items: List<ResumeItem>, lastSeenItemId: Long): ResumeTarget? {
    val lastSeenIndex = items.indexOfFirst { it.id == lastSeenItemId }
    val lastSeen = items.getOrNull(lastSeenIndex) ?: return null
    if (!lastSeen.isFinished) return ResumeTarget(lastSeen, ResumeAction.CONTINUE)

    return items.drop(lastSeenIndex + 1)
        .firstOrNull { !it.isFinished && !it.isFilteredOut && !it.isOtherReleaseOf(lastSeen) }
        ?.let { ResumeTarget(it, ResumeAction.START) }
}

/** The same chapter from another scanlator is not a next chapter. */
private fun ResumeItem.isOtherReleaseOf(other: ResumeItem): Boolean {
    return number != null && number == other.number && scanlator != other.scanlator
}
