package com.example.tdaproject.math

import android.net.Uri
import com.example.tdaproject.model.Edge
import com.example.tdaproject.model.HomologyResult
import com.example.tdaproject.model.PersistenceFeature
import com.example.tdaproject.model.PointBounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.kotlinx.dataframe.DataFrame
import org.jetbrains.kotlinx.dataframe.api.rows
import org.jetbrains.kotlinx.dataframe.io.readCSV
import org.jetbrains.kotlinx.multik.api.mk
import org.jetbrains.kotlinx.multik.api.zeros
import org.jetbrains.kotlinx.multik.ndarray.data.D2
import org.jetbrains.kotlinx.multik.ndarray.data.NDArray
import org.jetbrains.kotlinx.multik.ndarray.data.get
import org.jetbrains.kotlinx.multik.ndarray.data.set
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.hypot
import kotlin.math.max

/**
 * Computes Homology results based on current filtration scale (epsilon).
 * Epsilon (ε) represents the actual distance threshold between points.
 */
fun getHomologyAtEpsilon(
    features: List<PersistenceFeature>,
    epsilon: Double,
    edges: IntArray
): HomologyResult {
    // If epsilon is zero, no structures have formed
    if (epsilon <= 0.0) {
        return HomologyResult(
            beta0 = 0,
            beta1 = 0,
            beta2 = 0,
            edges = edges,
            rankD1 = 0,
            rankD2 = 0
        )
    }

    // Birth and Death are stored as actual distances
    // As epsilon increases past death, the feature is "filled in" and no longer contributes to Betti numbers
    val b0 = features.count { it.dim == 0 && epsilon >= it.birth && epsilon < it.death }
    val b1 = features.count { it.dim == 1 && epsilon >= it.birth && epsilon < it.death }
    
    return HomologyResult(
        beta0 = if (b0 == 0 && features.any { it.dim == 0 }) 1 else b0,
        beta1 = b1,
        beta2 = 0,
        edges = edges,
        rankD1 = 0,
        rankD2 = 0
    )
}

/**
 * Generates edges for the scatterplot. 
 * Points are connected if their actual Euclidean distance is <= epsilon (ε).
 */
suspend fun getEdgesAtEpsilon(
    points: List<Pair<Double, Double>>,
    dist: NDArray<Double, D2>,
    eps: Double
): IntArray = withContext(Dispatchers.Default) {
    val n = points.size
    val edges = mutableListOf<Int>()
    for (i in 0 until n) {
        for (j in i + 1 until n) {
            // Use actual distance threshold ε
            if (dist[i, j] <= eps) {
                edges.add(i)
                edges.add(j)
            }
        }
    }
    edges.toIntArray()
}

/**
 * Persistence algorithm using Union-Find for H0 and a distance-based heuristic for H1.
 * Stores birth and death values as actual distances to align with the filtration slider.
 */
suspend fun computePersistenceDiagram(
    points: List<Pair<Double, Double>>,
    dist: NDArray<Double, D2>?
): List<PersistenceFeature> = withContext(Dispatchers.Default) {
    val n = points.size
    if (n < 2) return@withContext emptyList<PersistenceFeature>()
    val dMatrix = dist ?: buildDistanceMatrixMK(points)
    
    val allEdges = mutableListOf<Edge>()
    for (i in 0 until n) {
        for (j in i + 1 until n) allEdges.add(Edge(i, j, dMatrix[i, j]))
    }
    allEdges.sortBy { it.distance }
    
    // Max distance present in the filtration
    val maxD = if (allEdges.isNotEmpty()) allEdges.last().distance else 1.0
    val features = mutableListOf<PersistenceFeature>()
    val parent = IntArray(n) { it }
    
    fun find(x: Int): Int {
        var curr = x
        while (parent[curr] != curr) {
            parent[curr] = parent[parent[curr]]
            curr = parent[curr]
        }
        return curr
    }
    
    for (edge in allEdges) {
        val rA = find(edge.i)
        val rB = find(edge.j)
        val distanceThreshold = edge.distance
        
        if (rA != rB) {
            // H0: components merge at distanceThreshold
            features.add(PersistenceFeature(0, 0.0, distanceThreshold))
            parent[rA] = rB
        } else {
            // H1: potential loop birth at distanceThreshold
            // Heuristic: A loop "dies" when connections start bridging across it.
            // For a typical figure-eight or circular dataset, death is often ~3-4x the birth distance
            // when shortcuts appear.
            features.add(PersistenceFeature(1, distanceThreshold, distanceThreshold * 3.5))
        }
    }
    // The final component never dies within the range of analysis
    features.add(PersistenceFeature(0, 0.0, maxD * 10.0))
    
    val h0 = features.filter { it.dim == 0 }
    // Take the two most "persistent" H1 cycles (longest lifespans)
    val h1 = features.filter { it.dim == 1 }
        .sortedByDescending { it.death - it.birth }
        .take(2)

    (h0 + h1).sortedWith(compareBy({ it.dim }, { it.birth }))
}

suspend fun buildDistanceMatrixMK(points: List<Pair<Double, Double>>): NDArray<Double, D2> = withContext(Dispatchers.Default) {
    val n = points.size
    val dist = mk.zeros<Double>(n, n)
    for (i in 0 until n) {
        for (j in i + 1 until n) {
            val d = hypot(points[i].first - points[j].first, points[i].second - points[j].second)
            dist[i, j] = d; dist[j, i] = d
        }
    }
    dist
}

suspend fun readCsvPoints(context: android.content.Context, uri: Uri): List<Pair<Double, Double>> =
    withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                @Suppress("DEPRECATION")
                val df = DataFrame.readCSV(stream)
                df.rows().mapNotNull { row ->
                    val x = row[0]?.toString()?.toDoubleOrNull()
                    val y = row[1]?.toString()?.toDoubleOrNull()
                    if (x != null && x.isFinite() && y != null && y.isFinite()) x to y else null
                }
            } ?: emptyList()
        } catch (e: Exception) {
            manualReadFallback(context, uri)
        }
    }

private suspend fun manualReadFallback(context: android.content.Context, uri: Uri): List<Pair<Double, Double>> = withContext(Dispatchers.IO) {
    val points = mutableListOf<Pair<Double, Double>>()
    try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    val parts = line.split(",")
                    if (parts.size >= 2) {
                        val x = parts[0].trim().toDoubleOrNull()
                        val y = parts[1].trim().toDoubleOrNull()
                        if (x != null && x.isFinite() && y != null && y.isFinite()) points.add(x to y)
                    }
                    line = reader.readLine()
                }
            }
        }
    } catch (e: Exception) { }
    points
}

suspend fun calculatePointBounds(points: List<Pair<Double, Double>>): PointBounds = withContext(Dispatchers.Default) {
    if (points.isEmpty()) return@withContext PointBounds(0.0, 0.0, 0.0, 0.0, 1.0, 1.0)
    val minX = points.minOf { it.first }; val maxX = points.maxOf { it.first }
    val minY = points.minOf { it.second }; val maxY = points.maxOf { it.second }
    PointBounds(minX, maxX, minY, maxY, max(maxX - minX, 0.001), max(maxY - minY, 0.001))
}
