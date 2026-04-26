package com.example.tdaproject.model

/**
 * Navigation state for the application.
 */
enum class Screen {
    HOME, LOGIC, UPLOAD, RESULTS
}

/**
 * Represents a single edge in the simplicial complex filtration.
 */
data class Edge(val i: Int, val j: Int, val distance: Double)

/**
 * Holds the topological computation results for a specific filtration scale.
 * Uses IntArray for edges to save memory and improve rendering performance.
 */
data class HomologyResult(
    val beta0: Int, 
    val beta1: Int, 
    val beta2: Int,
    val edges: IntArray, // Flat array: [src1, dst1, src2, dst2, ...]
    val rankD1: Int,
    val rankD2: Int
)

/**
 * Represents a topological feature with its dimension, birth, and death scale.
 */
data class PersistenceFeature(val dim: Int, val birth: Double, val death: Double)

/**
 * Pre-calculated bounds for the point cloud to avoid Main-thread work during rendering.
 */
data class PointBounds(
    val minX: Double, 
    val maxX: Double, 
    val minY: Double, 
    val maxY: Double,
    val rangeX: Double,
    val rangeY: Double
)
