package com.example.wardrobemodel2.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Wardrobe : Screen($$"wardrobe", "Wardrobe", Icons.Rounded.Checkroom)
    object Laundry : Screen("laundry", "Laundry", Icons.Rounded.LocalLaundryService)
    object Planner : Screen("planner", "Planner", Icons.Rounded.EventNote)
}

val navItems = listOf(
    Screen.Wardrobe,
    Screen.Laundry,
    Screen.Planner
)
