package com.ibfarm.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun BreederScreen(
    farmId: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text("DATA INDUKAN")

        Button(onClick = onBack) {
            Text("KEMBALI")
        }
    }
}
