package com.example.tdaproject.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FileUploadIcon(modifier: Modifier = Modifier) = Text("↑", fontWeight = FontWeight.Black, fontSize = 24.sp, modifier = modifier)
@Composable
fun HomeIcon(modifier: Modifier = Modifier) = Text("⌂", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = modifier)
@Composable
fun BackIcon(modifier: Modifier = Modifier) = Text("←", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = modifier)
@Composable
fun LogicIcon(modifier: Modifier = Modifier) = Text("⚙", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = modifier)

@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val logoId = context.resources.getIdentifier("tda_logo", "drawable", context.packageName)
    if (logoId != 0) {
        Image(
            painter = painterResource(id = logoId),
            contentDescription = "TDA Lab Logo",
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        Surface(
            modifier = modifier,
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("TDA LAB", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun LogicStep(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun PlotContainer(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Box(Modifier.fillMaxSize().background(Color.White).border(1.dp, Color.Gray).padding(8.dp)) { content() }
    }
}

@Composable
fun HomologyRow(symbol: String, name: String, explanation: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(symbol, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(50.dp))
        Column {
            Text(name, fontWeight = FontWeight.Bold); Text(explanation, style = MaterialTheme.typography.bodySmall)
        }
    }
}
