package com.example.ui.navigation

import com.example.data.model.Material

sealed class Screen {
    object Home : Screen()
    data class BranchDetails(val branchId: String, val branchName: String) : Screen()
    data class SemesterDetails(val branchId: String, val branchName: String, val semester: Int) : Screen()
    data class DocumentViewer(val material: Material) : Screen()
    object Search : Screen()
    object Bookmarks : Screen()
    object Settings : Screen()
    object AdminAuth : Screen()
    object AdminDashboard : Screen()
}
