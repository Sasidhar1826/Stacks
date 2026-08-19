package com.example.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Note
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

data class GroupIconOption(
    val id: String,
    val name: String,
    val icon: ImageVector
)

object IconsHelper {
    val allIcons: List<GroupIconOption> = listOf(
        GroupIconOption("checklist", "Checklist", Icons.Rounded.Checklist),
        GroupIconOption("shopping_cart", "Shopping", Icons.Rounded.ShoppingCart),
        GroupIconOption("bookmark", "Bookmark", Icons.Rounded.Bookmark),
        GroupIconOption("description", "Notes", Icons.Rounded.Description),
        GroupIconOption("work", "Work", Icons.Rounded.Work),
        GroupIconOption("home", "Home", Icons.Rounded.Home),
        GroupIconOption("fitness", "Fitness", Icons.Rounded.FitnessCenter),
        GroupIconOption("school", "Study", Icons.Rounded.School),
        GroupIconOption("code", "Code", Icons.Rounded.Code),
        GroupIconOption("build", "Projects", Icons.Rounded.Build),
        GroupIconOption("flight", "Travel", Icons.Rounded.Flight),
        GroupIconOption("cafe", "Lifestyle", Icons.Rounded.LocalCafe),
        GroupIconOption("money", "Finance", Icons.Rounded.AttachMoney),
        GroupIconOption("star", "Priority", Icons.Rounded.Star),
        GroupIconOption("pets", "Pets", Icons.Rounded.Pets),
        GroupIconOption("ideas", "Ideas", Icons.Rounded.Lightbulb),
        GroupIconOption("folder", "Folder", Icons.Rounded.Folder),
        GroupIconOption("inventory", "Inventory", Icons.Rounded.Inventory2),
        GroupIconOption("restaurant", "Meals", Icons.Rounded.Restaurant),
        GroupIconOption("recipe", "Recipes", Icons.AutoMirrored.Rounded.MenuBook),
        GroupIconOption("receipt", "Bills", Icons.AutoMirrored.Rounded.ReceiptLong),
        GroupIconOption("art", "Creative", Icons.Rounded.Brush),
        GroupIconOption("media", "Media", Icons.Rounded.Movie),
        GroupIconOption("music", "Audio", Icons.Rounded.MusicNote),
        GroupIconOption("favorite", "Favorites", Icons.Rounded.Favorite),
        GroupIconOption("quick_note", "Draft", Icons.AutoMirrored.Rounded.Note)
    )

    fun getIcon(iconName: String): ImageVector {
        return allIcons.find { it.id.equals(iconName, ignoreCase = true) }?.icon
            ?: Icons.Rounded.Folder
    }
}
