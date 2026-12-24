package eu.kanade.presentation.reader.novel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.layer.GraphicsLayer
import eu.kanade.presentation.reader.curl.PageTurnSnapshotLayer

/**
 * Keeps the composed page alive through a graphics layer.
 * A one-frame bitmap capture can permanently freeze unloaded images or stale interop content.
 *
 * The layer-replay path is content-agnostic and shared with the manga curl viewer.
 *
 * @param externalGraphicsLayer when supplied, this layer is used (and recorded into) instead of an
 *   internally-remembered one, so a caller can read the exact same layer this renderer draws with,
 *   e.g. to reuse it as another composable's back-of-page content, without a second,
 *   separately-recorded GraphicsLayer wrapping this one's draw output.
 */
@Composable
internal fun NovelPageTurnSnapshotRenderer(
    useSnapshotLayer: Boolean = true,
    modifier: Modifier = Modifier,
    externalGraphicsLayer: GraphicsLayer? = null,
    content: @Composable () -> Unit,
) {
    if (!useSnapshotLayer && externalGraphicsLayer == null) {
        Box(modifier = modifier.fillMaxSize()) {
            content()
        }
        return
    }
    PageTurnSnapshotLayer(
        modifier = modifier,
        externalGraphicsLayer = externalGraphicsLayer,
        content = content,
    )
}
