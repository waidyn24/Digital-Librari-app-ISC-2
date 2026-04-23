package com.aidynbek.digitallibrary.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aidynbek.digitallibrary.data.LibraryRepository
import com.aidynbek.digitallibrary.data.local.AppDatabase
import com.aidynbek.digitallibrary.data.local.ReportEntity
import com.aidynbek.digitallibrary.data.local.ResourceEntity
import com.aidynbek.digitallibrary.data.local.ViewEventEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LibraryViewModel(private val repository: LibraryRepository) : ViewModel() {
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All Categories")
    val selectedType = MutableStateFlow("All Types")

    val allResources = repository.resources.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val reports = repository.reports.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val viewEvents = repository.viewEvents.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredResources: StateFlow<List<ResourceEntity>> = combine(allResources, searchQuery, selectedCategory, selectedType) { resources, query, category, type ->
        resources.filter {
            (query.isBlank() || it.title.contains(query, true) || it.description.contains(query, true)) &&
                (category == "All Categories" || it.category == category) &&
                (type == "All Types" || it.type == type)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favorites: StateFlow<List<ResourceEntity>> = allResources
        .combine(searchQuery) { resources, query -> resources.filter { it.isFavorite && (query.isBlank() || it.title.contains(query, true)) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init { viewModelScope.launch { repository.seedIfNeeded() } }

    fun updateSearch(query: String) { searchQuery.value = query }
    fun updateCategory(category: String) { selectedCategory.value = category }
    fun updateType(type: String) { selectedType.value = type }
    fun resetFilters() { selectedCategory.value = "All Categories"; selectedType.value = "All Types"; searchQuery.value = "" }
    fun toggleFavorite(resource: ResourceEntity) = viewModelScope.launch { repository.toggleFavorite(resource) }
    fun openResource(resource: ResourceEntity) = viewModelScope.launch { repository.incrementView(resource) }
    fun submitReport(message: String) = viewModelScope.launch { if (message.isNotBlank()) repository.saveReport(message.trim()) }
    fun saveResource(resource: ResourceEntity) = viewModelScope.launch { repository.upsertResource(resource) }
    fun deleteResource(id: Int) = viewModelScope.launch { repository.deleteResource(id) }
    fun categories(resources: List<ResourceEntity>) = listOf("All Categories") + resources.map { it.category }.distinct().sorted()
    fun types(resources: List<ResourceEntity>) = listOf("All Types") + resources.map { it.type }.distinct().sorted()
    fun visitsByDay(events: List<ViewEventEntity>): List<Pair<String, Int>> {
        val formatter = SimpleDateFormat("MM/dd", Locale.getDefault())
        return events.groupBy { formatter.format(Date(it.timestamp)) }.mapValues { it.value.size }.toList().sortedBy { it.first }.takeLast(7)
    }
    fun formattedReportDate(report: ReportEntity): String = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(report.createdAt))
}

class LibraryViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val repository = LibraryRepository(AppDatabase.getInstance(context).appDao())
    override fun <T : ViewModel> create(modelClass: Class<T>): T = LibraryViewModel(repository) as T
}
