
package com.ibfarm.app

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CreateFarmScreen(
    onFarmCreated: (String) -> Unit
) {
    var farmName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "IB FARM",
            fontSize = 30.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Buat Peternakan", fontSize = 23.sp)

        Spacer(modifier = Modifier.height(8.dp))

        Text("Masukkan nama peternakan Anda.")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = farmName,
            onValueChange = { farmName = it },
            label = { Text("Nama Peternakan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                if (farmName.isBlank()) {
                    message = "Nama peternakan wajib diisi."
                    return@Button
                }

                scope.launch {
                    loading = true
                    message = ""

                    try {
                        val farmId = withContext(Dispatchers.IO) {
                            FarmRepository.createFarm(farmName)
                        }
                        onFarmCreated(farmId)
                    } catch (e: Exception) {
                        message = e.message
                            ?: "Gagal membuat peternakan."
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("BUAT PETERNAKAN")
            }
        }
    }
}


@Composable
fun FarmListScreen(
    farms: List<FarmInfo>,
    onFarmSelected: (String) -> Unit,
    onAddFarm: () -> Unit,
    onFarmsChanged: () -> Unit
) {
    var editingFarm by remember { mutableStateOf<FarmInfo?>(null) }
    var deletingFarm by remember { mutableStateOf<FarmInfo?>(null) }
    var newFarmName by remember { mutableStateOf("") }
    var confirmationName by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "IB FARM",
            fontSize = 30.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Peternakan Saya",
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Pilih peternakan yang ingin Anda kelola.")

        Spacer(modifier = Modifier.height(20.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        farms.forEach { farm ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = farm.name,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onFarmSelected(farm.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !loading
                    ) {
                        Text("PILIH PETERNAKAN")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                editingFarm = farm
                                newFarmName = farm.name
                                message = ""
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !loading
                        ) {
                            Text("EDIT")
                        }

                        OutlinedButton(
                            onClick = {
                                deletingFarm = farm
                                confirmationName = ""
                                message = ""
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !loading,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("HAPUS")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onAddFarm,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !loading
        ) {
            Text("+ TAMBAH PETERNAKAN")
        }
    }

    editingFarm?.let { farm ->
        AlertDialog(
            onDismissRequest = {
                if (!loading) editingFarm = null
            },
            title = {
                Text("Edit Nama Peternakan")
            },
            text = {
                OutlinedTextField(
                    value = newFarmName,
                    onValueChange = { newFarmName = it },
                    label = { Text("Nama Peternakan") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !loading && newFarmName.isNotBlank(),
                    onClick = {
                        scope.launch {
                            loading = true
                            message = ""

                            try {
                                withContext(Dispatchers.IO) {
                                    FarmRepository.updateFarmName(
                                        farm.id,
                                        newFarmName
                                    )
                                }

                                editingFarm = null
                                onFarmsChanged()

                            } catch (e: Exception) {
                                message = e.message
                                    ?: "Gagal mengubah nama peternakan."
                            } finally {
                                loading = false
                            }
                        }
                    }
                ) {
                    Text(if (loading) "Menyimpan..." else "SIMPAN")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingFarm = null },
                    enabled = !loading
                ) {
                    Text("BATAL")
                }
            }
        )
    }

    deletingFarm?.let { farm ->
        AlertDialog(
            onDismissRequest = {
                if (!loading) deletingFarm = null
            },
            title = {
                Text("Hapus Peternakan?")
            },
            text = {
                Column {
                    Text(
                        "Peternakan \"${farm.name}\" akan dihapus permanen."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Seluruh data terkait, termasuk kandang, indukan, DOC, penjualan, dan data keuangan, juga akan terhapus. Tindakan ini tidak bisa dibatalkan."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmationName,
                        onValueChange = { confirmationName = it },
                        label = { Text("Ketik nama peternakan untuk konfirmasi") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !loading &&
                        confirmationName.trim() == farm.name,
                    onClick = {
                        scope.launch {
                            loading = true
                            message = ""

                            try {
                                withContext(Dispatchers.IO) {
                                    FarmRepository.deleteFarm(farm.id)
                                }

                                deletingFarm = null
                                onFarmsChanged()

                            } catch (e: Exception) {
                                message = e.message
                                    ?: "Gagal menghapus peternakan."
                            } finally {
                                loading = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(if (loading) "Menghapus..." else "HAPUS PERMANEN")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingFarm = null },
                    enabled = !loading
                ) {
                    Text("BATAL")
                }
            }
        )
    }
}
