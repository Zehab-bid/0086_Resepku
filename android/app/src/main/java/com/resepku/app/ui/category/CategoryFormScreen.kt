package com.resepku.app.ui.category

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resepku.app.util.Validator

/**
 * CategoryFormScreen — form untuk menambah dan mengubah kategori (khusus admin).
 *
 * @param categoryId null untuk mode tambah, terisi ID untuk mode ubah
 * @param viewModel  CategoryViewModel bersama
 * @param onBack     kembali ke layar sebelumnya
 * @param onSuccess  dipanggil setelah kategori berhasil disimpan
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryFormScreen(
    categoryId: Int?,
    viewModel: CategoryViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = categoryId != null

    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var hasPopulated by remember { mutableStateOf(false) }

    var errorNama by remember { mutableStateOf<String?>(null) }
    var errorDeskripsi by remember { mutableStateOf<String?>(null) }

    // Muat detail kategori jika dalam mode ubah
    LaunchedEffect(categoryId) {
        viewModel.resetFormState()
        if (categoryId != null) {
            viewModel.loadCategory(categoryId)
        }
    }

    // Isi field setelah data kategori berhasil dimuat
    LaunchedEffect(uiState.selectedCategory) {
        val selected = uiState.selectedCategory
        if (isEditMode && selected != null && !hasPopulated) {
            nama = selected.nama
            deskripsi = selected.deskripsi ?: ""
            hasPopulated = true
        }
    }

    // Kembali ke daftar setelah simpan berhasil
    LaunchedEffect(uiState.isFormSuccess) {
        if (uiState.isFormSuccess) {
            viewModel.resetFormState()
            onSuccess()
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.resetFormState() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Ubah Kategori" else "Tambah Kategori") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        if (uiState.isDetailLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        errorNama = Validator.validateCategoryNama(it)
                    },
                    label = { Text("Nama Kategori *") },
                    isError = errorNama != null,
                    supportingText = {
                        Text(errorNama ?: "${nama.trim().length}/50 karakter")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = {
                        deskripsi = it
                        errorDeskripsi = Validator.validateCategoryDeskripsi(it)
                    },
                    label = { Text("Deskripsi (opsional)") },
                    isError = errorDeskripsi != null,
                    supportingText = {
                        Text(errorDeskripsi ?: "${deskripsi.trim().length}/255 karakter")
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!uiState.formError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.formError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        errorNama = Validator.validateCategoryNama(nama)
                        errorDeskripsi = Validator.validateCategoryDeskripsi(deskripsi)
                        if (errorNama == null && errorDeskripsi == null) {
                            viewModel.saveCategory(categoryId, nama, deskripsi)
                        }
                    },
                    enabled = !uiState.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}
