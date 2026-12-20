package com.resepku.app.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.resepku.app.data.remote.dto.AdminUserDto
import com.resepku.app.util.Validator

/**
 * UserFormDialog — dialog tambah (nama, email, password, peran)
 * dan ubah (nama, peran saja tanpa password) pengguna oleh Admin.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormDialog(
    initialUser: AdminUserDto?,
    isSaving: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onCreate: (nama: String, email: String, password: String, role: String) -> Unit,
    onUpdate: (nama: String, role: String) -> Unit
) {
    val isEdit = initialUser != null

    var nama by remember(initialUser) { mutableStateOf(initialUser?.nama ?: "") }
    var email by remember(initialUser) { mutableStateOf(initialUser?.email ?: "") }
    var password by remember(initialUser) { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var role by remember(initialUser) {
        mutableStateOf(
            Validator.USER_ROLE_OPTIONS.firstOrNull {
                it.equals(initialUser?.role, ignoreCase = true)
            } ?: "user"
        )
    }
    var roleExpanded by remember { mutableStateOf(false) }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorEmail by remember { mutableStateOf<String?>(null) }
    var errorPass by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(if (isEdit) "Ubah Pengguna" else "Tambah Pengguna") },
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
                        errorNama = if (!Validator.isValidNama(it)) "Nama minimal 2 karakter" else null
                    },
                    label = { Text("Nama Lengkap *") },
                    isError = errorNama != null,
                    supportingText = { if (errorNama != null) Text(errorNama!!) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isEdit) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorEmail = if (!Validator.isValidEmail(it)) "Format email tidak valid" else null
                        },
                        label = { Text("Email *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = errorEmail != null,
                        supportingText = { if (errorEmail != null) Text(errorEmail!!) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorPass = if (!Validator.isValidPassword(it)) "Password minimal 8 karakter" else null
                        },
                        label = { Text("Password *") },
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = errorPass != null,
                        supportingText = { if (errorPass != null) Text(errorPass!!) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = roleExpanded,
                    onExpandedChange = { roleExpanded = !roleExpanded }
                ) {
                    OutlinedTextField(
                        value = if (role == "admin") "Admin" else "User",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Peran *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = roleExpanded,
                        onDismissRequest = { roleExpanded = false }
                    ) {
                        Validator.USER_ROLE_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(if (option == "admin") "Admin" else "User") },
                                onClick = {
                                    role = option
                                    roleExpanded = false
                                }
                            )
                        }
                    }
                }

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
                    errorNama = if (!Validator.isValidNama(nama)) "Nama minimal 2 karakter" else null
                    if (isEdit) {
                        if (errorNama == null) {
                            onUpdate(nama, role)
                        }
                    } else {
                        errorEmail = if (!Validator.isValidEmail(email)) "Format email tidak valid" else null
                        errorPass = if (!Validator.isValidPassword(password)) "Password minimal 8 karakter" else null
                        if (errorNama == null && errorEmail == null && errorPass == null) {
                            onCreate(nama, email, password, role)
                        }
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
