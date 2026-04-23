package com.aidynbek.digitallibrary.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM resources ORDER BY title ASC")
    fun observeResources(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM view_events ORDER BY timestamp DESC")
    fun observeViewEvents(): Flow<List<ViewEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResources(items: List<ResourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(item: ResourceEntity): Long

    @Update
    suspend fun updateResource(item: ResourceEntity)

    @Query("DELETE FROM resources WHERE id = :resourceId")
    suspend fun deleteResource(resourceId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(item: ReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertViewEvent(item: ViewEventEntity)

    @Query("SELECT COUNT(*) FROM resources")
    suspend fun countResources(): Int
}
