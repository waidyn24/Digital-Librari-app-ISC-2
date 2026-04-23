package com.aidynbek.digitallibrary.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aidynbek.digitallibrary.ui.components.EmptyState
import com.aidynbek.digitallibrary.ui.components.ResourceCard
import com.aidynbek.digitallibrary.viewmodel.LibraryViewModel

@Composable
fun SavedScreen(viewModel: LibraryViewModel) {
    val favorites by viewModel.favorites.collectAsState()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("My bookmarks", style = MaterialTheme.typography.headlineMedium) }
        if (favorites.isEmpty()) item { EmptyState("You do not have saved resources yet.") } else items(favorites, key = { it.id }) { resource -> ResourceCard(resource, viewModel::openResource, viewModel::toggleFavorite) }
    }
}
