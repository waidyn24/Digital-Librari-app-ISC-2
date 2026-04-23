package com.aidynbek.digitallibrary.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.RemoveRedEye
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.aidynbek.digitallibrary.data.local.ResourceEntity
import com.aidynbek.digitallibrary.ui.theme.AccentCyan
import com.aidynbek.digitallibrary.ui.theme.AccentEnd
import com.aidynbek.digitallibrary.ui.theme.AccentStart
import com.aidynbek.digitallibrary.ui.theme.BorderSoft
import com.aidynbek.digitallibrary.ui.theme.SurfacePrimary
import com.aidynbek.digitallibrary.ui.theme.SurfaceSecondary
import com.aidynbek.digitallibrary.ui.theme.TextSecondary

@Composable
fun ResourceCard(resource: ResourceEntity, onOpen: (ResourceEntity) -> Unit, onToggleFavorite: (ResourceEntity) -> Unit, modifier: Modifier = Modifier) {
    var showDetails by remember { mutableStateOf(false) }
    Card(modifier = modifier.fillMaxWidth().clickable { showDetails = true }, colors = CardDefaults.cardColors(containerColor = SurfacePrimary), border = BorderStroke(1.dp, BorderSoft), shape = RoundedCornerShape(24.dp)) {
        AsyncImage(model = resource.imageUrl, contentDescription = resource.title, modifier = Modifier.fillMaxWidth().height(220.dp))
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(resource.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(resource.description, maxLines = 2, overflow = TextOverflow.Ellipsis, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(resource.category) })
                AssistChip(onClick = {}, label = { Text(resource.type) })
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.RemoveRedEye, contentDescription = null, tint = AccentCyan)
                    Text("${resource.viewCount} views", color = TextSecondary)
                }
                IconButton(onClick = { onToggleFavorite(resource) }) {
                    Icon(if (resource.isFavorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = null)
                }
            }
            Button(onClick = { onOpen(resource); showDetails = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Open")
            }
        }
    }
    if (showDetails) ResourceDetailDialog(resource, { showDetails = false }, onOpen, onToggleFavorite)
}

@Composable
private fun ResourceDetailDialog(resource: ResourceEntity, onDismiss: () -> Unit, onOpen: (ResourceEntity) -> Unit, onToggleFavorite: (ResourceEntity) -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = { onOpen(resource); context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(resource.externalUrl))) }) { Text("Open link") } },
        dismissButton = { TextButton(onClick = { onToggleFavorite(resource) }) { Text(if (resource.isFavorite) "Remove bookmark" else "Save") } },
        title = { Text(resource.title) },
        text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { Text(resource.description); Text("Author: ${resource.author}"); Text("Category: ${resource.category}"); Text("Type: ${resource.type}"); Text("Year: ${resource.year}"); Text("Views: ${resource.viewCount}") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(label: String, options: List<String>, selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(value = selected, onValueChange = {}, modifier = Modifier.menuAnchor().fillMaxWidth(), readOnly = true, label = { Text(label) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) })
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelected(option); expanded = false }) }
        }
    }
}

@Composable
fun AnalyticsChart(data: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceSecondary), border = BorderStroke(1.dp, BorderSoft)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Visits in the last days", style = MaterialTheme.typography.titleMedium)
            if (data.isEmpty()) {
                Text("No views yet", color = TextSecondary)
            } else {
                Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                    val maxValue = (data.maxOfOrNull { it.second } ?: 1).toFloat()
                    val barWidth = size.width / (data.size * 1.8f)
                    data.forEachIndexed { index, (_, value) ->
                        val x = (index * barWidth * 1.8f) + barWidth / 2
                        val barHeight = (value / maxValue) * (size.height - 20.dp.toPx())
                        drawRoundRect(brush = Brush.verticalGradient(listOf(AccentStart, AccentEnd)), topLeft = Offset(x, size.height - barHeight), size = Size(barWidth, barHeight), cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    data.forEach { (label, value) -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(label, color = TextSecondary); Text(value.toString()) } }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = SurfaceSecondary), border = BorderStroke(1.dp, BorderSoft)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { Text(title, color = TextSecondary); Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().border(1.dp, BorderSoft, RoundedCornerShape(24.dp)).background(Color.Transparent, RoundedCornerShape(24.dp)).padding(32.dp), contentAlignment = Alignment.Center) { Text(message, color = TextSecondary) }
}
