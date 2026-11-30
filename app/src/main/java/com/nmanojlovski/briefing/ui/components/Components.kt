package com.nmanojlovski.briefing.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nmanojlovski.briefing.ui.theme.Navy

// Pieces shared by several screens.

@Composable
fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
    }
}

// Navy top bars with white text, in light and dark mode.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun brandTopBarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = Navy,
    scrolledContainerColor = Navy,
    titleContentColor = Color.White,
    navigationIconContentColor = Color.White,
    actionIconContentColor = Color.White
)
