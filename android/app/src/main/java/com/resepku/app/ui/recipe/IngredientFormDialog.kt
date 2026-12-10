package com.resepku.app.ui.recipe

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resepku.app.data.remote.dto.IngredientDto
import com.resepku.app.util.Validator

/**
 * IngredientFormDialog — dialog untuk menambah atau mengubah bahan resep.
 */
@Composable
fun IngredientFormDialog(
    initialIngredient: IngredientDto?,
    isSaving: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSave: (namaBahan: String, jumlah: String, satuan: String, catatan: String) -> Unit
) {
    val isEdit = initialIngredient != null

    var namaBahan by remember(initialIngredient) { mutableStateOf(initialIngredient?.namaBahan ?: "") }
    var jumlah by remember(initialIngredient) { mutableStateOf(initialIngredient?.jumlah ?: "") }
    var satuan by remember(initialIngredient) { mutableStateOf(initialIngredient?.satuan ?: "") }
    var catatan by remember(initialIngredient) { mutableStateOf(initialIngredient?.catatan ?: "") }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorJumlah by remember { mutableStateOf<String?>(null) }
    var errorSatuan by remember { mutableStateOf<String?>(null) }
    var errorCatatan by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(if (isEdit) "Ubah Bahan" else "Tambah Bahan") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = namaBahan,
                    onValueChange = {
                        namaBahan = it
                        errorNama = Validator.validateIngredientNama(it)
                    },
                    label = { Text("Nama Bahan *") },
                    isError = errorNama != null,
                    supportingText = { if (errorNama != null) Text(errorNama!!) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = jumlah,
                        onValueChange = {
                            jumlah = it
                            errorJumlah = Validator.validateIngredientShortField(it, "Jumlah")
                        },
                        label = { Text("Jumlah") },
                        isError = errorJumlah != null,
                        supportingText = { if (errorJumlah != null) Text(errorJumlah!!) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = satuan,
                        onValueChange = {
                            satuan = it
                            errorSatuan = Validator.validateIngredientShortField(it, "Satuan")
                        },
                        label = { Text("Satuan") },
                        isError = errorSatuan != null,
                        supportingText = { if (errorSatuan != null) Text(errorSatuan!!) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = catatan,
                    onValueChange = {
                        catatan = it
                        errorCatatan = Validator.validateIngredientCatatan(it)
                    },
                    label = { Text("Catatan (opsional)") },
                    isError = errorCatatan != null,
                    supportingText = { if (errorCatatan != null) Text(errorCatatan!!) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!serverError.isNullOrBlank()) {
                    Text(
                        text = serverError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    errorNama = Validator.validateIngredientNama(namaBahan)
                    errorJumlah = Validator.validateIngredientShortField(jumlah, "Jumlah")
                    errorSatuan = Validator.validateIngredientShortField(satuan, "Satuan")
                    errorCatatan = Validator.validateIngredientCatatan(catatan)

                    val valid = listOf(errorNama, errorJumlah, errorSatuan, errorCatatan).all { it == null }
                    if (valid) {
                        onSave(namaBahan, jumlah, satuan, catatan)
                    }
                },
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Batal")
            }
        }
    )
}
