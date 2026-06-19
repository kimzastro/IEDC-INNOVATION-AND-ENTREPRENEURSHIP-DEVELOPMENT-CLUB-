package com.example.data.repository

import com.example.data.local.MaterialDao
import com.example.data.model.Material
import kotlinx.coroutines.flow.Flow

class MaterialRepository(private val materialDao: MaterialDao) {
    val allMaterials: Flow<List<Material>> = materialDao.getAllMaterials()
    val bookmarkedMaterials: Flow<List<Material>> = materialDao.getBookmarkedMaterials()

    fun getMaterialsByBranchAndSemester(branchId: String, semester: Int): Flow<List<Material>> {
        return materialDao.getMaterialsByBranchAndSemester(branchId, semester)
    }

    suspend fun getMaterialById(id: Int): Material? {
        return materialDao.getMaterialById(id)
    }

    suspend fun insertMaterial(material: Material): Long {
        return materialDao.insertMaterial(material)
    }

    suspend fun updateMaterial(material: Material) {
        materialDao.updateMaterial(material)
    }

    suspend fun deleteMaterial(material: Material) {
        materialDao.deleteMaterial(material)
    }

    suspend fun toggleBookmark(id: Int, isBookmarked: Boolean) {
        materialDao.updateBookmarkStatus(id, isBookmarked)
    }

    fun searchMaterials(query: String): Flow<List<Material>> {
        return materialDao.searchMaterials(query)
    }
}
