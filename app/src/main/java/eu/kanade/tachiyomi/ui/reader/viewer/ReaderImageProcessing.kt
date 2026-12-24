package eu.kanade.tachiyomi.ui.reader.viewer

import eu.kanade.tachiyomi.ui.reader.model.InsertPage
import eu.kanade.tachiyomi.ui.reader.model.ReaderPage
import okio.BufferedSource
import tachiyomi.core.common.util.system.ImageUtil

/**
 * The dual-page image knobs the [processReaderImage] pipeline needs, so it does not depend on
 * `PagerConfig` (which is `PagerViewer`-typed). Values come from the viewer's own config.
 */
data class ReaderImageProcessingConfig(
    val dualPageSplit: Boolean,
    val dualPageInvert: Boolean,
    val dualPageRotateToFit: Boolean,
    val dualPageRotateToFitInvert: Boolean,
    val joinDoublePages: Boolean,
)

/**
 * The image-processing pipeline lifted from `PagerPageHolder`: wide-page detection with a regroup
 * trigger, `dualPageRotateToFit` rotation, and `dualPageSplit` half-splitting (including the
 * `InsertPage` second-half path). Shared by the pager and the manga curl viewer so both apply the
 * exact same rules.
 *
 * @param page the page being decoded; an [InsertPage] is the split's synthetic second half.
 * @param imageSource the raw decoded stream.
 * @param isL2R left-to-right reading direction (drives which half [InsertPage] vs the base page keep).
 * @param onWideDetected fired the first time [page] is found to be a wide image, so the caller can
 *   flip `page.isWide` and trigger a regroup when `joinDoublePages` is on.
 * @param onRequestSplit fired when a non-insert wide page must be split — the caller inserts an
 *   [InsertPage] for the second half into its item list.
 */
fun processReaderImage(
    config: ReaderImageProcessingConfig,
    page: ReaderPage,
    imageSource: BufferedSource,
    isL2R: Boolean,
    onWideDetected: () -> Unit,
    onRequestSplit: () -> Unit,
): BufferedSource = runReaderImagePipeline(
    config = config,
    page = page,
    imageSource = imageSource,
    isL2R = isL2R,
    onWideDetected = onWideDetected,
    onRequestSplit = onRequestSplit,
    unchanged = { it },
    rotate = ImageUtil::rotateImage,
    split = ImageUtil::splitInHalf,
)

/**
 * [processReaderImage] for holders that show the result in a [ReaderPageImageView]: rotated and
 * split pages come back as a decoded bitmap, skipping the lossy JPEG q=100 re-encode and the second
 * decode of the stream variant. Falls back to the stream variant when the bitmap decode fails
 * (`peek()` leaves the source unconsumed for that).
 */
internal fun processReaderImageForDisplay(
    config: ReaderImageProcessingConfig,
    page: ReaderPage,
    imageSource: BufferedSource,
    isL2R: Boolean,
    onWideDetected: () -> Unit,
    onRequestSplit: () -> Unit,
): ProcessedPageImage = runReaderImagePipeline(
    config = config,
    page = page,
    imageSource = imageSource,
    isL2R = isL2R,
    onWideDetected = onWideDetected,
    onRequestSplit = onRequestSplit,
    unchanged = { ProcessedPageImage.Encoded(it) },
    rotate = { source, rotation ->
        ImageUtil.rotateImageBitmap(source.peek(), rotation)
            ?.let { ProcessedPageImage.Decoded(it) }
            ?: ProcessedPageImage.Encoded(ImageUtil.rotateImage(source, rotation))
    },
    split = { source, side ->
        // Region-decode only the kept half.
        ImageUtil.splitInHalfBitmap(source.peek(), side)
            ?.let { ProcessedPageImage.Decoded(it) }
            ?: ProcessedPageImage.Encoded(ImageUtil.splitInHalf(source, side))
    },
)

private inline fun <T> runReaderImagePipeline(
    config: ReaderImageProcessingConfig,
    page: ReaderPage,
    imageSource: BufferedSource,
    isL2R: Boolean,
    onWideDetected: () -> Unit,
    onRequestSplit: () -> Unit,
    unchanged: (BufferedSource) -> T,
    rotate: (BufferedSource, Float) -> T,
    split: (BufferedSource, ImageUtil.Side) -> T,
): T {
    val isDoublePage = ImageUtil.isWideImage(imageSource)
    if (isDoublePage && !page.isWide) {
        page.isWide = true
        onWideDetected()
    }

    if (config.dualPageRotateToFit) {
        if (!isDoublePage) return unchanged(imageSource)
        val rotation = if (config.dualPageRotateToFitInvert) -90f else 90f
        return rotate(imageSource, rotation)
    }

    // joinDoublePages wins over dualPageSplit: the halves of a joined spread are raw ReaderPages
    // that are not list items, so splitting them produced a duplicate of the same half.
    if (!config.dualPageSplit || config.joinDoublePages) {
        return unchanged(imageSource)
    }

    if (page !is InsertPage) {
        if (!isDoublePage) return unchanged(imageSource)
        onRequestSplit()
    }

    return split(imageSource, splitSide(config, page, isL2R))
}

private fun splitSide(config: ReaderImageProcessingConfig, page: ReaderPage, isL2R: Boolean): ImageUtil.Side {
    // L2R keeps the left half on the base page and the right half on its InsertPage; R2L mirrors it.
    val side = if (isL2R == (page is InsertPage)) ImageUtil.Side.RIGHT else ImageUtil.Side.LEFT
    if (!config.dualPageInvert) return side
    return when (side) {
        ImageUtil.Side.RIGHT -> ImageUtil.Side.LEFT
        ImageUtil.Side.LEFT -> ImageUtil.Side.RIGHT
    }
}
