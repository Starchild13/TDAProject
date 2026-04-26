package com.example.tdaproject

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.tdaproject.math.buildDistanceMatrixMK
import com.example.tdaproject.math.calculatePointBounds
import com.example.tdaproject.math.getEdgesAtEpsilon
import com.example.tdaproject.math.getHomologyAtEpsilon
import com.example.tdaproject.math.computePersistenceDiagram
import com.example.tdaproject.math.readCsvPoints
import com.example.tdaproject.model.PersistenceFeature
import com.example.tdaproject.model.PointBounds
import com.example.tdaproject.model.Screen
import com.example.tdaproject.ui.HomeScreen
import com.example.tdaproject.ui.LogicScreen
import com.example.tdaproject.ui.ResultsScreen
import com.example.tdaproject.ui.UploadScreen
import kotlinx.coroutines.launch
import org.jetbrains.kotlinx.multik.ndarray.data.D2
import org.jetbrains.kotlinx.multik.ndarray.data.NDArray
import kotlin.math.max

/**
 * Entry point of the Android application.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TDAApp() }
    }
}

/**
 * Root UI Composable managing the global state, navigation, and data processing.
 */
@Composable
fun TDAApp() {
    // ---- Global Application State ----
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var points by remember { mutableStateOf<List<Pair<Double, Double>>>(emptyList()) }
    var pointBounds by remember { mutableStateOf<PointBounds?>(null) }
    var distanceMatrix by remember { mutableStateOf<NDArray<Double, D2>?>(null) }
    var fileName by remember { mutableStateOf<String?>(null) }
    var beta0 by remember { mutableStateOf<Int?>(null) }
    var beta1 by remember { mutableStateOf<Int?>(null) }
    var beta2 by remember { mutableStateOf<Int?>(null) }
    var rankD1 by remember { mutableStateOf<Int?>(null) }
    var rankD2 by remember { mutableStateOf<Int?>(null) }
    var edgesToDraw by remember { mutableStateOf(IntArray(0)) }
    var epsilon by remember { mutableDoubleStateOf(0.0) }
    
    // tracks the cumulative epsilon to keep previously formed connections
    var maxEpsilonReached by remember { mutableDoubleStateOf(0.0) }
    
    var isComputing by remember { mutableStateOf(false) }
    var persistenceFeatures by remember { mutableStateOf<List<PersistenceFeature>>(emptyList()) }
    var selectedPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Update maxEpsilonReached to ensure connectivity is monotonic
    LaunchedEffect(epsilon) {
        if (epsilon > maxEpsilonReached) {
            maxEpsilonReached = epsilon
        }
    }

    // Use LaunchedEffect to handle heavy computation whenever the filtration scale updates
    LaunchedEffect(epsilon, points, distanceMatrix, persistenceFeatures) {
        val dist = distanceMatrix
        if (points.isNotEmpty() && dist != null) {
            // Calculate connections: Points are connected if distance <= current epsilon
            val currentEdges = getEdgesAtEpsilon(points, dist, epsilon)
            edgesToDraw = currentEdges
            
            // Update homology results based on the current epsilon
            val homology = getHomologyAtEpsilon(persistenceFeatures, epsilon, currentEdges)
            beta0 = homology.beta0
            beta1 = homology.beta1
            beta2 = homology.beta2
            rankD1 = homology.rankD1
            rankD2 = homology.rankD2
        }
    }

    // Show toast when a point is selected
    LaunchedEffect(selectedPoint) {
        selectedPoint?.let { (x, y) ->
            Toast.makeText(context, "Point: (${"%.3f".format(x)}, ${"%.3f".format(y)})", Toast.LENGTH_SHORT).show()
        }
    }

    // ---- File Ingestion logic ----
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { u ->
            scope.launch {
                isComputing = true
                val pts = readCsvPoints(context, u)

                if (pts.size >= 2) {
                    points = pts
                    fileName = u.lastPathSegment
                    
                    // Precompute distance matrix
                    val dists = buildDistanceMatrixMK(pts)
                    distanceMatrix = dists
                    
                    // Precompute bounds for rendering
                    pointBounds = calculatePointBounds(pts)
                    
                    // Reset filtration memory for new dataset
                    maxEpsilonReached = 0.0
                    epsilon = 0.0
                    
                    // Compute full persistence diagram once
                    persistenceFeatures = computePersistenceDiagram(pts, dists)
                    
                    // Switch to analysis view
                    currentScreen = Screen.RESULTS
                }
                isComputing = false
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (currentScreen) {
                Screen.HOME -> HomeScreen(
                    onNavigateToLogic = { currentScreen = Screen.LOGIC },
                    onNavigateToUpload = { currentScreen = Screen.UPLOAD }
                )
                Screen.LOGIC -> LogicScreen(onBack = { currentScreen = Screen.HOME })
                Screen.UPLOAD -> UploadScreen(
                    isComputing = isComputing,
                    onUploadClick = { filePickerLauncher.launch("text/*") },
                    onBack = { currentScreen = Screen.HOME }
                )
                Screen.RESULTS -> ResultsScreen(
                    points = points,
                    fileName = fileName,
                    beta0 = beta0,
                    beta1 = beta1,
                    beta2 = beta2,
                    rankD1 = rankD1,
                    rankD2 = rankD2,
                    edgesToDraw = edgesToDraw,
                    pointBounds = pointBounds,
                    epsilon = epsilon,
                    persistenceFeatures = persistenceFeatures,
                    onEpsilonChange = { newEps ->
                        epsilon = newEps
                    },
                    onPointSelected = { pt: Pair<Double, Double>? ->
                        selectedPoint = pt
                    },
                    onHomeClick = { 
                        points = emptyList()
                        distanceMatrix = null
                        pointBounds = null
                        selectedPoint = null
                        currentScreen = Screen.HOME 
                    }
                )
            }
        }
    }
}
