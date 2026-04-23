package com.aidynbek.digitallibrary.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aidynbek.digitallibrary.ui.components.EmptyState
import com.aidynbek.digitallibrary.ui.components.FilterDropdown
import com.aidynbek.digitallibrary.ui.components.ResourceCard
import com.aidynbek.digitallibrary.viewmodel.LibraryViewModel

@Composable
fun LibraryScreen(viewModel: LibraryViewModel) {
    val allResources by viewModel.allResources.collectAsState()
    val resources by viewModel.filteredResources.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedType by viewModel.selectedType.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Browse resources", style = MaterialTheme.typography.headlineMedium) }
        item { OutlinedTextField(value = query, onValueChange = viewModel::updateSearch, modifier = Modifier.fillMaxWidth(), label = { Text("Search books, articles, databases...") }) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterDropdown("Category", viewModel.categories(allResources), selectedCategory, viewModel::updateCategory)
                FilterDropdown("Type", viewModel.types(allResources), selectedType, viewModel::updateType)
                Button(onClick = viewModel::resetFilters, modifier = Modifier.fillMaxWidth()) { Text("Reset filters") }
            }
        }
        if (resources.isEmpty()) item { EmptyState("No resources found.") } else items(resources, key = { it.id }) { resource -> ResourceCard(resource, viewModel::openResource, viewModel::toggleFavorite) }
    }
}
