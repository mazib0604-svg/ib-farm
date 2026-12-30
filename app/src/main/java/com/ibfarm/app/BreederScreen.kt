
package com.ibfarm.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun BreederScreen(
    farmId: String,
    onBack: () -> Unit
) {
    var breeders by remember {
        mutableStateOf<List<BreederInfo>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(farmId) {
        isLoading = true
        errorMessage = null

        try {
            breeders = withContext(Dispatchers.IO) {
                FarmRepository.getBreeders(farmId)
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Gagal mengambil data indukan"
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "DATA INDUKAN",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onBack) {
            Text("KEMBALI")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage ?: "Terjadi kesalahan",
                    color = MaterialTheme.colorScheme.error
                )
            }

            breeders.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada data indukan.")
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(breeders) { breeder ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = breeder.code,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = breeder.name?.takeIf {
                                        it.isNotBlank()
                                    } ?: "Belum diberi nama"
                                )

                                Text("Jenis: ${breeder.breed ?: "-"}")

                                Text(
                                    "Kelamin: ${
                                        if (breeder.sex == "jantan")
                                            "Jantan"
                                        else
                                            "Betina"
                                    }"
                                )

                                Text(
                                    "Tanggal masuk: ${breeder.entryDate}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
