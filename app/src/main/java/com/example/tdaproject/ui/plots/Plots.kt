package com.example.tdaproject.ui.plots

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.example.tdaproject.model.PersistenceFeature
import com.example.tdaproject.model.PointBounds
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun PersistenceBarcodePlot(features: List<PersistenceFeature>, currentEpsilon: Double) {
    val maxDeath = remember(features) { 
        max(features.maxOfOrNull { it.death } ?: 1.0, 0.000001)
    }

    Canvas(modifier = Modifier.fillMaxSize().background(Color.White)) {
        val w = size.width
        val h = size.height
        if (features.isEmpty()) return@Canvas
        
        val paddingX = w * 0.05f
        val effectiveWidth = w * 0.9f
        
        val barSpacing = h / features.size
        val strokeWidth = (barSpacing * 0.7f).coerceIn(4f, 16f)

        features.forEachIndexed { idx, f ->
            // Dimension 0 (Components) = Red, Dimension 1 (Loops/Holes) = Blue
            val color = if (f.dim == 0) Color(0xFFEF5350) else Color(0xFF1E88E5)
            
            // Only draw bars that have been born
            if (currentEpsilon >= f.birth) {
                val startX = paddingX + (f.birth / maxDeath * effectiveWidth).toFloat()
                // Bars grow with epsilon up to their death point
                val endX = paddingX + (min(f.death, currentEpsilon) / maxDeath * effectiveWidth).toFloat()
                
                val y = idx * barSpacing + barSpacing / 2
                
                if (startX.isFinite() && endX.isFinite()) {
                    drawLine(color, Offset(startX, y), Offset(endX, y), strokeWidth)
                    
                    // Draw a faint gray line for the remaining potential lifespan of the feature
                    val fullEndX = paddingX + (f.death / maxDeath * effectiveWidth).toFloat()
                    if (fullEndX > endX) {
                        drawLine(Color.LightGray.copy(alpha = 0.2f), Offset(endX, y), Offset(fullEndX, y), strokeWidth)
                    }
                }
            }
        }
    }
}

@Composable
fun ScatterPlot(
    points: List<Pair<Double, Double>>, 
    edges: IntArray, 
    bounds: PointBounds?,
    onPointSelected: (Pair<Double, Double>?) -> Unit
) {
    if (points.isEmpty() || bounds == null) return

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale *= zoomChange
        offset += offsetChange
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(points, bounds) {
                detectTapGestures { tapOffset ->
                    val margin = 0.08f
                    val padX = size.width * margin
                    val padY = size.height * margin
                    val drawW = size.width * (1 - 2 * margin)
                    val drawH = size.height * (1 - 2 * margin)

                    var bestPoint: Pair<Double, Double>? = null
                    var minDistance = Double.MAX_VALUE

                    points.forEach { pt ->
                        val px = (padX + (pt.first - bounds.minX) / bounds.rangeX * drawW).toFloat()
                        val py = (padY + (1 - (pt.second - bounds.minY) / bounds.rangeY) * drawH).toFloat()
                        
                        val transformedX = px * scale + offset.x
                        val transformedY = py * scale + offset.y
                        
                        val dx = tapOffset.x - transformedX
                        val dy = tapOffset.y - transformedY
                        val dist = sqrt((dx * dx + dy * dy).toDouble())
                        
                        if (dist < minDistance && dist < 60) { 
                            minDistance = dist
                            bestPoint = pt
                        }
                    }
                    onPointSelected(bestPoint)
                }
            }
            .transformable(state = state)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            val w = size.width
            val h = size.height
            
            val margin = 0.08f
            val padX = w * margin
            val padY = h * margin
            val drawW = w * (1 - 2 * margin)
            val drawH = h * (1 - 2 * margin)

            fun scaleX(x: Double) = (padX + (x - bounds.minX) / bounds.rangeX * drawW).toFloat()
            fun scaleY(y: Double) = (padY + (1 - (y - bounds.minY) / bounds.rangeY) * drawH).toFloat()

            // Increased edge limit to 100,000 for high-density datasets
            val edgeCount = edges.size / 2
            val edgeLimit = 100000
            val visibleEdgesCount = if (edgeCount > edgeLimit) edgeLimit else edgeCount
            
            for (i in 0 until visibleEdgesCount) {
                val src = edges[i * 2]
                val dst = edges[i * 2 + 1]
                if (src in points.indices && dst in points.indices) {
                    drawLine(
                        Color.Black.copy(alpha = 0.6f), // Solid black for high-contrast connections
                        Offset(scaleX(points[src].first), scaleY(points[src].second)),
                        Offset(scaleX(points[dst].first), scaleY(points[dst].second)), 
                        2.5f / scale // Bolder stroke
                    )
                }
            }

            // Draw points
            points.forEach { pt ->
                drawCircle(Color(0xFFD32F2F), 7f / scale, Offset(scaleX(pt.first), scaleY(pt.second)))
            }
        }
    }
}
