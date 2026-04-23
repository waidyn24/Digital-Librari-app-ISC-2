package com.aidynbek.digitallibrary.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aidynbek.digitallibrary.data.local.ResourceEntity
import com.aidynbek.digitallibrary.ui.components.AnalyticsChart
import com.aidynbek.digitallibrary.ui.components.StatCard
import com.aidynbek.digitallibrary.ui.theme.SurfacePrimary
import com.aidynbek.digitallibrary.viewmodel.LibraryViewModel

@Composable
fun AdminScreen(viewModel: LibraryViewModel) {
    val resources by viewModel.allResources.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val events by viewModel.viewEvents.collectAsState()
    var editorResource by remember { mutableStateOf<ResourceEntity?>(null) }
    var isCreating by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Admin panel", style = MaterialTheme.typography.headlineMedium) }
        item { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) { StatCard("Resources", resources.size.toString(), Modifier.weight(1f)); StatCard("Reports", reports.size.toString(), Modifier.weight(1f)) } }
        item { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) { StatCard("Favorites", resources.count { it.isFavorite }.toString(), Modifier.weight(1f)); StatCard("Total views", resources.sumOf { it.viewCount }.toString(), Modifier.weight(1f)) } }
        item { AnalyticsChart(viewModel.visitsByDay(events)) }
        item { Button(onClick = { isCreating = true }, modifier = Modifier.fillMaxWidth()) { Text("Add new resource") } }
        item { Text("Manage resources", style = MaterialTheme.typography.titleLarge) }
        items(resources, key = { it.id }) { resource ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfacePrimary)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(resource.title, style = MaterialTheme.typography.titleMedium)
                    Text("${resource.category} • ${resource.type} • ${resource.viewCount} views")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { editorResource = resource }, modifier = Modifier.weight(1f)) { Text("Edit") }
                        Button(onClick = { viewModel.deleteResource(resource.id) }, modifier = Modifier.weight(1f)) { Text("Delete") }
                    }
                }
            }
        }
        item { Text("User reports", style = MaterialTheme.typography.titleLarge) }
        if (reports.isEmpty()) item { Card(colors = CardDefaults.cardColors(containerColor = SurfacePrimary)) { Text("No reports yet.", modifier = Modifier.padding(16.dp)) } } else items(reports, key = { it.id }) { report ->
            Card(colors = CardDefaults.cardColors(containerColor = SurfacePrimary)) { Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(report.message); Text(viewModel.formattedReportDate(report)) } }
        }
    }

    if (isCreating) ResourceEditorDialog(null, { isCreating = false }) { viewModel.saveResource(it); isCreating = false }
    editorResource?.let { current -> ResourceEditorDialog(current, { editorResource = null }) { viewModel.saveResource(it); editorResource = null } }
}

@Composable
private fun ResourceEditorDialog(resource: ResourceEntity?, onDismiss: () -> Unit, onSave: (ResourceEntity) -> Unit) {
    var title by remember(resource) { mutableStateOf(resource?.title ?: "") }
    var description by remember(resource) { mutableStateOf(resource?.description ?: "") }
    var category by remember(resource) { mutableStateOf(resource?.category ?: "Computer Science") }
    var type by remember(resource) { mutableStateOf(resource?.type ?: "Book") }
    var author by remember(resource) { mutableStateOf(resource?.author ?: "") }
    var year by remember(resource) { mutableStateOf(resource?.year?.toString() ?: "2024") }
    var imageUrl by remember(resource) { mutableStateOf(resource?.imageUrl ?: "") }
    var externalUrl by remember(resource) { mutableStateOf(resource?.externalUrl ?: "https://") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = { onSave(ResourceEntity(id = resource?.id ?: 0, title = title, description = description, category = category, type = type, author = author, year = year.toIntOrNull() ?: 2024, imageUrl = imageUrl, externalUrl = externalUrl, isFavorite = resource?.isFavorite ?: false, viewCount = resource?.viewCount ?: 0)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(if (resource == null) "New resource" else "Edit resource") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }) }
                item { OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }) }
                item { OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }) }
                item { OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type") }) }
                item { OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }) }
                item { OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year") }) }
                item { OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") }) }
                item { OutlinedTextField(value = externalUrl, onValueChange = { externalUrl = it }, label = { Text("External URL") }) }
            }
        },
    )
}
