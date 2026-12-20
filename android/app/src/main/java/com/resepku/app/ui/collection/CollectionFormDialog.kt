package com.resepku.app.ui.collection

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resepku.app.data.remote.dto.CollectionDto
import com.resepku.app.util.Validator

/**
 * CollectionFormDialog — dialog untuk menambah atau mengubah koleksi resep.
 */
@Composable
fun CollectionFormDialog(
    initialCollection: CollectionDto?,
    isSaving: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSave: (nama: String, deskripsi: String) -> Unit
) {
    val isEdit = initialCollection != null
    var nama by remember(initialCollection) { mutableStateOf(initialCollection?.nama ?: "") }
    var deskripsi by remember(initialCollection) { mutableStateOf(initialCollection?.deskripsi ?: "") }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorDeskripsi by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(if (isEdit) "Ubah Koleksi" else "Tambah Koleksi") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        errorNama = Validator.validateCollectionNama(it)
                    },
                    label = { Text("Nama Koleksi *") },
                    isError = errorNama != null,
                    supportingText = { Text(errorNama ?: "${nama.trim().length}/100 karakter") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = {
                        deskripsi = it
                        errorDeskripsi = Validator.validateCollectionDeskripsi(it)
                    },
                    label = { Text("Deskripsi (opsional)") },
                    isError = errorDeskripsi != null,
                    supportingText = { Text(errorDeskripsi ?: "${deskripsi.trim().length}/255 karakter") },
                    minLines = 2,
                    maxLines = 4,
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
                    errorNama = Validator.validateCollectionNama(nama)
                    errorDeskripsi = Validator.validateCollectionDeskripsi(deskripsi)
                    if (errorNama == null && errorDeskripsi == null) {
                        onSave(nama, deskripsi)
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
