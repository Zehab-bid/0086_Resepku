package com.resepku.app.ui.recipe

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.resepku.app.util.ImageHelper
import com.resepku.app.util.Validator
import java.io.File

/**
 * RecipeFormScreen — form untuk menambah dan mengubah resep.
 * Validasi tiap field dilakukan lewat util/Validator dengan pesan error di bawah field.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeFormScreen(
    recipeId: Int?,
    viewModel: RecipeViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isEditMode = recipeId != null

    var judul by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var deskripsi by remember { mutableStateOf("") }
    var langkah by remember { mutableStateOf("") }
    var durasiText by remember { mutableStateOf("") }
    var porsiText by remember { mutableStateOf("") }
    var kesulitan by remember { mutableStateOf(Validator.DIFFICULTY_OPTIONS.first()) }
    var isPublic by remember { mutableStateOf(true) }
    var existingFotoUrl by remember { mutableStateOf<String?>(null) }
    var localPhotoFile by remember { mutableStateOf<File?>(null) }
    var hasPopulated by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            localPhotoFile = ImageHelper.copyUriToInternalFile(context, uri)
        }
    }

    var categoryExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }

    var errorJudul by remember { mutableStateOf<String?>(null) }
    var errorCategory by remember { mutableStateOf<String?>(null) }
    var errorDurasi by remember { mutableStateOf<String?>(null) }
    var errorPorsi by remember { mutableStateOf<String?>(null) }
    var errorKesulitan by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(recipeId) {
        viewModel.resetFormState()
        viewModel.loadCategories()
        if (recipeId != null) {
            viewModel.loadRecipeDetail(recipeId)
        }
    }

    LaunchedEffect(uiState.selectedRecipe) {
        val selected = uiState.selectedRecipe
        if (isEditMode && selected != null && selected.id == recipeId && !hasPopulated) {
            judul = selected.judul
            selectedCategoryId = selected.categoryId
            deskripsi = selected.deskripsi ?: ""
            langkah = selected.langkah ?: ""
            durasiText = selected.durasiMenit.toString()
            porsiText = selected.porsi.toString()
            kesulitan = Validator.DIFFICULTY_OPTIONS.firstOrNull {
                it.equals(selected.kesulitan, ignoreCase = true)
            } ?: Validator.DIFFICULTY_OPTIONS.first()
            isPublic = selected.isPublic
            existingFotoUrl = selected.fotoUrl
            hasPopulated = true
        }
    }

    LaunchedEffect(uiState.isFormSuccess) {
        if (uiState.isFormSuccess) {
            viewModel.resetFormState()
            onSuccess()
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.resetFormState() }
    }

    val selectedCategoryName = uiState.categories
        .firstOrNull { it.id == selectedCategoryId }
        ?.nama ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Ubah Resep" else "Tambah Resep") },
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
        if (isEditMode && uiState.isDetailLoading && !hasPopulated) {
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ===== Foto Resep (Pilih & Pratinjau) =====
                val previewModel: Any? = localPhotoFile ?: ImageHelper.buildImageUrl(existingFotoUrl)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Pratinjau foto resep",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Belum ada foto resep",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (previewModel != null) "Ganti Foto Resep" else "Pilih Foto dari Galeri")
                }

                // ===== Judul =====
                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        judul = it
                        errorJudul = Validator.validateRecipeJudul(it)
                    },
                    label = { Text("Judul Resep *") },
                    isError = errorJudul != null,
                    supportingText = {
                        Text(errorJudul ?: "${judul.trim().length}/120 karakter")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // ===== Dropdown Kategori =====
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori *") },
                        placeholder = { Text("Pilih kategori") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        isError = errorCategory != null,
                        supportingText = { if (errorCategory != null) Text(errorCategory!!) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        uiState.categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.nama) },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    errorCategory = null
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // ===== Durasi & Porsi =====
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = durasiText,
                        onValueChange = {
                            durasiText = it
                            errorDurasi = Validator.validatePositiveInt(it, "Durasi")
                        },
                        label = { Text("Durasi (menit) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = errorDurasi != null,
                        supportingText = { if (errorDurasi != null) Text(errorDurasi!!) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = porsiText,
                        onValueChange = {
                            porsiText = it
                            errorPorsi = Validator.validatePositiveInt(it, "Porsi")
                        },
                        label = { Text("Porsi *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = errorPorsi != null,
                        supportingText = { if (errorPorsi != null) Text(errorPorsi!!) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // ===== Dropdown Kesulitan =====
                ExposedDropdownMenuBox(
                    expanded = difficultyExpanded,
                    onExpandedChange = { difficultyExpanded = !difficultyExpanded }
                ) {
                    OutlinedTextField(
                        value = kesulitan,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tingkat Kesulitan *") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = difficultyExpanded)
                        },
                        isError = errorKesulitan != null,
                        supportingText = { if (errorKesulitan != null) Text(errorKesulitan!!) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = difficultyExpanded,
                        onDismissRequest = { difficultyExpanded = false }
                    ) {
                        Validator.DIFFICULTY_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    kesulitan = option
                                    errorKesulitan = null
                                    difficultyExpanded = false
                                }
                            )
                        }
                    }
                }

                // ===== Deskripsi =====
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (opsional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                // ===== Langkah Memasak =====
                OutlinedTextField(
                    value = langkah,
                    onValueChange = { langkah = it },
                    label = { Text("Langkah Memasak (opsional)") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )

                // ===== Switch Publik / Privat =====
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bagikan ke Publik", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isPublic) "Semua pengguna bisa melihat resep ini" else "Hanya Anda yang bisa melihat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it }
                    )
                }

                if (!uiState.formError.isNullOrBlank()) {
                    Text(
                        text = uiState.formError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        errorJudul = Validator.validateRecipeJudul(judul)
                        errorCategory = Validator.validateRecipeCategory(selectedCategoryId)
                        errorDurasi = Validator.validatePositiveInt(durasiText, "Durasi")
                        errorPorsi = Validator.validatePositiveInt(porsiText, "Porsi")
                        errorKesulitan = Validator.validateRecipeDifficulty(kesulitan)

                        val valid = listOf(
                            errorJudul, errorCategory, errorDurasi, errorPorsi, errorKesulitan
                        ).all { it == null }

                        if (valid) {
                            viewModel.saveRecipe(
                                id = recipeId,
                                judul = judul,
                                categoryId = selectedCategoryId,
                                deskripsi = deskripsi,
                                langkah = langkah,
                                durasiText = durasiText,
                                porsiText = porsiText,
                                kesulitan = kesulitan,
                                isPublic = isPublic,
                                localPhotoFile = localPhotoFile,
                                existingFotoUrl = existingFotoUrl
                            )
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
                        Text("Simpan Resep")
                    }
                }
            }
        }
    }
}
