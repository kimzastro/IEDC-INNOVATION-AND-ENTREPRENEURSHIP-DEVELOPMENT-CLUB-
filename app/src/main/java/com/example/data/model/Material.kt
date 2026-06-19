package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "materials")
data class Material(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val branchId: String,
    val semester: Int, // 1 to 8
    val category: String, // "PYQs", "Notes", "Short Notes"
    val tags: String, // Comma-separated tags
    val content: String, // Actual file content text
    val isBookmarked: Boolean = false,
    val pdfPath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
