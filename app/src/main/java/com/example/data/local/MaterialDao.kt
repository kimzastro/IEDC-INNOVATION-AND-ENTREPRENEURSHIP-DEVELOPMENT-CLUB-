package com.example.data.local

import androidx.room.*
import com.example.data.model.Material
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {
    @Query("SELECT * FROM materials ORDER BY timestamp DESC")
    fun getAllMaterials(): Flow<List<Material>>

    @Query("SELECT * FROM materials WHERE branchId = :branchId AND semester = :semester ORDER BY timestamp DESC")
    fun getMaterialsByBranchAndSemester(branchId: String, semester: Int): Flow<List<Material>>

    @Query("SELECT * FROM materials WHERE id = :id")
    suspend fun getMaterialById(id: Int): Material?

    @Query("SELECT * FROM materials WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun getBookmarkedMaterials(): Flow<List<Material>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: Material): Long

    @Update
    suspend fun updateMaterial(material: Material)

    @Delete
    suspend fun deleteMaterial(material: Material)

    @Query("UPDATE materials SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmarkStatus(id: Int, isBookmarked: Boolean)

    @Query("SELECT * FROM materials WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchMaterials(query: String): Flow<List<Material>>
}
