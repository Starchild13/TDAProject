package com.example.tdaproject.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tdaproject.model.PersistenceFeature
import com.example.tdaproject.model.PointBounds
import com.example.tdaproject.ui.plots.PersistenceBarcodePlot
import com.example.tdaproject.ui.plots.ScatterPlot

/**
 * HOME PAGE: Displays the app logo and main navigation buttons.
 *
 * @param onNavigateToLogic Callback to navigate to the logic explanation screen.
 * @param onNavigateToUpload Callback to navigate to the data upload screen.
 */
@Composable
fun HomeScreen(onNavigateToLogic: () -> Unit, onNavigateToUpload: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        AppLogo(modifier = Modifier.fillMaxWidth(0.4f).aspectRatio(1f))
        Spacer(Modifier.height(48.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onNavigateToUpload,
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Analyze Data", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    FileUploadIcon()
                }
            }
            OutlinedButton(
                onClick = onNavigateToLogic,
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("How it Works (Logic)", fontSize = 18.sp)
                    LogicIcon()
                }
            }
        }
    }
}

/**
 * UPLOAD SCREEN: Provides the interface for selecting a dataset to analyze.
 *
 * @param isComputing Whether the application is currently processing data.
 * @param onUploadClick Callback invoked when the "Select CSV" button is clicked.
 * @param onBack Callback to return to the home screen.
 */
@Composable
fun UploadScreen(isComputing: Boolean, onUploadClick: () -> Unit, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(16.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BackIcon()
                Text("Home", fontSize = 10.sp)
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Upload Data", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp))
            if (isComputing) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Processing dataset...")
            } else {
                Button(
                    onClick = onUploadClick,
                    modifier = Modifier.height(100.dp).width(240.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Select CSV", fontSize = 18.sp)
                        FileUploadIcon()
                    }
                }
            }
        }
    }
}

/**
 * LOGIC SCREEN: Explains the computational steps of Topological Data Analysis.
 *
 * @param onBack Callback to return to the home screen.
 */
@Composable
fun LogicScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BackIcon()
                    Text("Home", fontSize = 10.sp)
                }
            }
            Text("Computational Logic", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
        LogicStep("1. Point Cloud to Distance Matrix", "Every (x,y) point is compared using the Euclidean formula.")
        LogicStep("2. The Vietoris-Rips Filtration", "Balls are grown around points. Edges and triangles form based on radius ε.")
        LogicStep("3. Boundary Matrices (∂₁, ∂₂)", "∂₁ maps edges to vertices. ∂₂ maps triangles to edges.")
        LogicStep("4. Incremental Reduction (Ripser)", "Matrix rank is found by reducing columns one-by-one to save memory.")
        LogicStep("5. Calculating Betti Numbers", "Formula: β₀ = |V|-rank(∂₁), β₁ = (|E|-rank(∂₁))-rank(∂₂)")
        Spacer(Modifier.height(32.dp))
    }
}

/**
 * RESULTS SCREEN: Displays the visual and mathematical results of the TDA analysis.
 *
 * @param points The point cloud data as a list of (x, y) pairs.
 * @param fileName The name of the file being analyzed.
 * @param beta0 The 0th Betti number, representing connected components.
 * @param beta1 The 1st Betti number, representing 1D loops.
 * @param beta2 The 2nd Betti number, representing 2D voids.
 * @param rankD1 The rank of the first boundary matrix.
 * @param rankD2 The rank of the second boundary matrix.
 * @param edgesToDraw Flat array of point indices defining edges to be drawn.
 * @param pointBounds Pre-calculated bounds for normalization and scaling of the plot.
 * @param epsilon The current filtration radius used for visualization.
 * @param persistenceFeatures List of persistent homology features (birth/death times).
 * @param onEpsilonChange Callback triggered when the epsilon slider is moved.
 * @param onPointSelected Callback triggered when a point is tapped in the scatter plot.
 * @param onHomeClick Callback to return to the home screen.
 */
@Composable
fun ResultsScreen(
    points: List<Pair<Double, Double>>,
    fileName: String?,
    beta0: Int?,
    beta1: Int?,
    beta2: Int?,
    rankD1: Int?,
    rankD2: Int?,
    edgesToDraw: IntArray,
    pointBounds: PointBounds?,
    epsilon: Double,
    persistenceFeatures: List<PersistenceFeature>,
    onEpsilonChange: (Double) -> Unit,
    onPointSelected: (Pair<Double, Double>?) -> Unit,
    onHomeClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Homology Results", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = onHomeClick) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Home", fontSize = 12.sp); HomeIcon(modifier = Modifier.size(16.dp))
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        Text("Filtration Radius (ε): ${"%.2f".format(epsilon)}", fontWeight = FontWeight.Medium)
        Slider(
            value = epsilon.toFloat(),
            onValueChange = { onEpsilonChange(it.toDouble()) },
            valueRange = 0f..1f
        )

        Spacer(Modifier.height(16.dp))
        
        // Plots stacked vertically
        Column(modifier = Modifier.fillMaxWidth()) {
            PlotContainer("Scatterplot", Modifier.fillMaxWidth().height(320.dp)) { 
                ScatterPlot(points, edgesToDraw, pointBounds, onPointSelected)
            }
            Spacer(Modifier.height(24.dp))
            PlotContainer("Persistence Barcode", Modifier.fillMaxWidth().height(300.dp)) { 
                PersistenceBarcodePlot(persistenceFeatures, epsilon)
            }
        }

        Spacer(Modifier.height(24.dp))
        
        // TDA ANALYSIS Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("TDA ANALYSIS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                
                MathHomologyRow("H₀", beta0, "Connected Components")
                MathHomologyRow("H₁", beta1, "One-Dimensional Loops")
                MathHomologyRow("H₂", beta2, "Two-Dimensional Voids")
                
                Spacer(Modifier.height(12.dp))
                Text("Betti Numbers (ranks):", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("β₀ = ${beta0 ?: "?"}", fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                Text("β₁ = ${beta1 ?: "?"}", fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                Text("β₂ = ${beta2 ?: "?"}", fontFamily = FontFamily.Monospace, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(64.dp))
    }
}

/**
 * A stylized row that displays a homology group label and its corresponding rank (Betti number).
 * It uses mathematical notation (e.g., H₀ ≅ ℤ) where appropriate.
 *
 * @param label The label of the homology group (e.g., "H₀", "H₁").
 * @param rank The calculated rank (Betti number) of the group.
 * @param description A brief explanation of what this homology group represents.
 */
@Composable
fun MathHomologyRow(label: String, rank: Int?, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val mathText = buildAnnotatedString {
            // H_n symbol
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp)) {
                append(label[0])
            }
            withStyle(SpanStyle(fontSize = 14.sp, baselineShift = BaselineShift.Subscript)) {
                append(label.substring(1))
            }
            
            append(" ≅ ")
            
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)) {
                if (rank == null) {
                    append("?")
                } else if (rank == 0) {
                    append("0")
                } else {
                    if (rank == 1) {
                        append("ℤ")
                    } else if (rank <= 3) {
                        val components = List(rank) { "ℤ" }.joinToString(" ⊕ ")
                        append(components)
                    } else {
                        append("ℤ")
                        withStyle(SpanStyle(fontSize = 14.sp, baselineShift = BaselineShift.Superscript)) {
                            append(rank.toString())
                        }
                    }
                }
            }
            
            // Connection indicator for H0
            if (label == "H₀" && rank == 1) {
                withStyle(SpanStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Color.Gray)) {
                    append(" (it's connected)")
                }
            }
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(text = mathText)
        }
        
        Text(
            text = description, 
            style = MaterialTheme.typography.bodySmall, 
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
