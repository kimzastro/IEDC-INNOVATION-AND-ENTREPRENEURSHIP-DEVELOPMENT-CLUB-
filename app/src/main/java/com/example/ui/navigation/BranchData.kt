package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class Branch(
    val id: String,
    val name: String,
    val subtitle: String,
    val icon: ImageVector
)

val AllBranches = listOf(
    Branch(
        id = "cse_core",
        name = "CSE Core",
        subtitle = "Computer Science (Core)",
        icon = Icons.Default.Laptop
    ),
    Branch(
        id = "cse_aiml",
        name = "CSE AI/ML",
        subtitle = "CSE - Artificial Intelligence & ML",
        icon = Icons.Default.AutoAwesome
    ),
    Branch(
        id = "cse_ds",
        name = "CSE DS",
        subtitle = "CSE - Data Science",
        icon = Icons.Default.BarChart
    ),
    Branch(
        id = "ece",
        name = "ECE",
        subtitle = "Electronics & Communication",
        icon = Icons.Default.Memory
    ),
    Branch(
        id = "eee",
        name = "EEE",
        subtitle = "Electrical & Electronics",
        icon = Icons.Default.ElectricBolt
    ),
    Branch(
        id = "me",
        name = "ME",
        subtitle = "Mechanical Engineering",
        icon = Icons.Default.Settings
    ),
    Branch(
        id = "ce",
        name = "CE",
        subtitle = "Civil Engineering",
        icon = Icons.Default.Apartment
    ),
    Branch(
        id = "it",
        name = "IT",
        subtitle = "Information Technology",
        icon = Icons.Default.Storage
    ),
    Branch(
        id = "chemical",
        name = "Chemical",
        subtitle = "Chemical Engineering",
        icon = Icons.Default.Science
    ),
    Branch(
        id = "aerospace",
        name = "Aerospace",
        subtitle = "Aerospace Engineering",
        icon = Icons.Default.Flight
    )
)
