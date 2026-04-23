package com.aidynbek.digitallibrary.data

import com.aidynbek.digitallibrary.data.local.AppDao
import com.aidynbek.digitallibrary.data.local.ReportEntity
import com.aidynbek.digitallibrary.data.local.ResourceEntity
import com.aidynbek.digitallibrary.data.local.ViewEventEntity
import kotlinx.coroutines.flow.Flow

class LibraryRepository(private val dao: AppDao) {
    val resources: Flow<List<ResourceEntity>> = dao.observeResources()
    val reports: Flow<List<ReportEntity>> = dao.observeReports()
    val viewEvents: Flow<List<ViewEventEntity>> = dao.observeViewEvents()

    suspend fun seedIfNeeded() { if (dao.countResources() == 0) dao.insertResources(SeedData.resources) }
    suspend fun toggleFavorite(resource: ResourceEntity) { dao.updateResource(resource.copy(isFavorite = !resource.isFavorite)) }
    suspend fun incrementView(resource: ResourceEntity) {
        dao.updateResource(resource.copy(viewCount = resource.viewCount + 1))
        dao.insertViewEvent(ViewEventEntity(resourceId = resource.id, timestamp = System.currentTimeMillis()))
    }
    suspend fun saveReport(message: String) { dao.insertReport(ReportEntity(message = message, createdAt = System.currentTimeMillis())) }
    suspend fun upsertResource(resource: ResourceEntity) { if (resource.id == 0) dao.insertResource(resource) else dao.updateResource(resource) }
    suspend fun deleteResource(id: Int) { dao.deleteResource(id) }
}
