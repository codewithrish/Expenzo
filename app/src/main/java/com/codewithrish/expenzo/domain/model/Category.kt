package com.codewithrish.expenzo.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(
    val displayName: String,
    val icon: ImageVector
) {
    STAFF("Staff", Icons.Default.Person),
    TRAVEL("Travel", Icons.Default.Home),
    FOOD("Food", Icons.Default.Face),
    UTILITY("Utility", Icons.Default.Build)
}