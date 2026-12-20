package com.resepku.app.ui.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import com.resepku.app.util.ImageHelper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resepku.app.data.remote.dto.IngredientDto
import com.resepku.app.data.remote.dto.RecipeDto
import com.resepku.app.ui.collection.CollectionFormDialog
import com.resepku.app.ui.collection.CollectionUiState
import com.resepku.app.ui.collection.CollectionViewModel
import kotlinx.coroutines.launch

/**
 * RecipeDetailScreen — halaman detail informasi resep.
 *
 * Otorisasi UI:
 * - Tombol Ubah hanya tampil untuk pemilik resep.
 * - Tombol Hapus tampil untuk pemilik resep atau admin.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Int,
    currentUserId: Int?,
    isAdmin: Boolean,
    viewModel: RecipeViewModel,
    ingredientViewModel: IngredientViewModel,
    collectionViewModel: CollectionViewModel,
    onBack: () -> Unit,
    onEditRecipe: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val ingredientState by ingredientViewModel.uiState.collectAsState()
    val collectionState by collectionViewModel.uiState.collectAsState()
    val recipe = uiState.selectedRecipe
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var ingredientToDelete by remember { mutableStateOf<IngredientDto?>(null) }
    var showIngredientDialog by remember { mutableStateOf(false) }
    var ingredientToEdit by remember { mutableStateOf<IngredientDto?>(null) }
    var showSaveToCollectionDialog by remember { mutableStateOf(false) }
    var showNewCollectionDialog by remember { mutableStateOf(false) }

    LaunchedEffect(recipeId) {
        viewModel.resetDeleteState()
        viewModel.loadRecipeDetail(recipeId)
        ingredientViewModel.loadIngredients(recipeId)
        collectionViewModel.loadCollections()
    }

    LaunchedEffect(collectionState.isFormSuccess) {
        if (collectionState.isFormSuccess && showNewCollectionDialog) {
            showNewCollectionDialog = false
            collectionViewModel.resetFormState()
        }
    }

    LaunchedEffect(ingredientState.isFormSuccess) {
        if (ingredientState.isFormSuccess) {
            showIngredientDialog = false
            ingredientToEdit = null
            ingredientViewModel.resetFormState()
        }
    }

    LaunchedEffect(uiState.isDeleteSuccess) {
        if (uiState.isDeleteSuccess) {
            viewModel.resetDeleteState()
            onBack()
        }
    }

    LaunchedEffect(uiState.actionMessage) {
        val msg = uiState.actionMessage
        if (!uiState.isDeleteSuccess && !msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    LaunchedEffect(ingredientState.actionMessage) {
        val msg = ingredientState.actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            ingredientViewModel.clearActionMessage()
        }
    }

    val isOwner = recipe != null && currentUserId != null && recipe.userId == currentUserId
    val canDelete = isOwner || isAdmin

    if (showDeleteDialog && recipe != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Resep") },
            text = { Text("Yakin ingin menghapus resep \"${recipe.judul}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteRecipe(recipeId)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    ingredientToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { ingredientToDelete = null },
            title = { Text("Hapus Bahan") },
            text = { Text("Yakin ingin menghapus bahan \"${target.namaBahan}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        ingredientViewModel.deleteIngredient(recipeId, target.id)
                        ingredientToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { ingredientToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showIngredientDialog) {
        IngredientFormDialog(
            initialIngredient = ingredientToEdit,
            isSaving = ingredientState.isSaving,
            serverError = ingredientState.formError,
            onDismiss = {
                showIngredientDialog = false
                ingredientToEdit = null
                ingredientViewModel.resetFormState()
            },
            onSave = { nama, jumlah, satuan, catatan ->
                ingredientViewModel.saveIngredient(
                    recipeId = recipeId,
                    ingredientId = ingredientToEdit?.id,
                    namaBahan = nama,
                    jumlah = jumlah,
                    satuan = satuan,
                    catatan = catatan
                )
            }
        )
    }

    if (showNewCollectionDialog) {
        CollectionFormDialog(
            initialCollection = null,
            isSaving = collectionState.isSaving,
            serverError = collectionState.formError,
            onDismiss = {
                showNewCollectionDialog = false
                collectionViewModel.resetFormState()
            },
            onSave = { nama, deskripsi ->
                collectionViewModel.saveCollection(null, nama, deskripsi)
            }
        )
    }

    if (showSaveToCollectionDialog) {
        SaveToCollectionDialog(
            collectionState = collectionState,
            onDismiss = { showSaveToCollectionDialog = false },
            onSelectCollection = { collectionId ->
                showSaveToCollectionDialog = false
                collectionViewModel.addRecipeToCollection(collectionId, recipeId) { msg ->
                    coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                }
            },
            onCreateNewCollection = {
                collectionViewModel.resetFormState()
                showNewCollectionDialog = true
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(onClick = {
                    ingredientToEdit = null
                    ingredientViewModel.resetFormState()
                    showIngredientDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Bahan")
                }
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Detail Resep") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (isOwner) {
                        IconButton(onClick = { onEditRecipe(recipeId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Ubah Resep")
                        }
                    }
                    if (canDelete) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus Resep")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        when {
            uiState.isDetailLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.detailError != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.detailError ?: "Gagal memuat detail resep",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadRecipeDetail(recipeId) }) {
                        Text("Coba Lagi")
                    }
                }
            }

            recipe != null -> {
                RecipeDetailContent(
                    recipe = recipe,
                    isOwner = isOwner,
                    ingredientState = ingredientState,
                    onSearchIngredient = { ingredientViewModel.onQueryChange(it) },
                    onRetryIngredients = { ingredientViewModel.loadIngredients(recipeId) },
                    onEditIngredient = {
                        ingredientToEdit = it
                        ingredientViewModel.resetFormState()
                        showIngredientDialog = true
                    },
                    onDeleteIngredient = { ingredientToDelete = it },
                    onSaveToCollection = {
                        collectionViewModel.loadCollections()
                        showSaveToCollectionDialog = true
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun RecipeDetailContent(
    recipe: RecipeDto,
    isOwner: Boolean,
    ingredientState: IngredientUiState,
    onSearchIngredient: (String) -> Unit,
    onRetryIngredients: () -> Unit,
    onEditIngredient: (IngredientDto) -> Unit,
    onDeleteIngredient: (IngredientDto) -> Unit,
    onSaveToCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ===== Foto Resep =====
        val imageUrl = ImageHelper.buildImageUrl(recipe.fotoUrl)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (imageUrl != null) {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = recipe.judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ===== Judul & Pembuat =====
        Column {
            Text(
                text = recipe.judul,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Oleh ${recipe.authorName ?: "-"} • ${recipe.categoryName ?: "Tanpa Kategori"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // ===== Info Meta (Durasi, Porsi, Kesulitan, Visibilitas) =====
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = {},
                leadingIcon = {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text("${recipe.durasiMenit} mnt") }
            )
            AssistChip(
                onClick = {},
                leadingIcon = {
                    Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text("${recipe.porsi} porsi") }
            )
            AssistChip(
                onClick = {},
                label = { Text(recipe.kesulitan) }
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (recipe.isPublic) Icons.Default.Public else Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (recipe.isPublic) "Resep Publik" else "Resep Privat",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        OutlinedButton(
            onClick = onSaveToCollection,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Simpan ke Koleksi")
        }

        // ===== Deskripsi =====
        DetailSectionCard(
            title = "Deskripsi",
            body = recipe.deskripsi?.takeIf { it.isNotBlank() } ?: "Tidak ada deskripsi."
        )

        // ===== Bahan-bahan (CRUDS) =====
        IngredientsSectionCard(
            isOwner = isOwner,
            state = ingredientState,
            onSearchChange = onSearchIngredient,
            onRetry = onRetryIngredients,
            onEdit = onEditIngredient,
            onDelete = onDeleteIngredient
        )

        // ===== Langkah Memasak =====
        DetailSectionCard(
            title = "Langkah Memasak",
            body = recipe.langkah?.takeIf { it.isNotBlank() } ?: "Belum ada langkah memasak."
        )
    }
}

@Composable
private fun IngredientsSectionCard(
    isOwner: Boolean,
    state: IngredientUiState,
    onSearchChange: (String) -> Unit,
    onRetry: () -> Unit,
    onEdit: (IngredientDto) -> Unit,
    onDelete: (IngredientDto) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Bahan-bahan",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = state.query,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari bahan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            when {
                state.isLoading && state.ingredients.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }

                state.error != null && state.ingredients.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = onRetry) {
                            Text("Coba Lagi")
                        }
                    }
                }

                state.ingredients.isEmpty() -> {
                    Text(
                        text = "Belum ada bahan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }

                else -> {
                    state.ingredients.forEachIndexed { index, item ->
                        if (index > 0) HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val takaran = listOfNotNull(
                                    item.jumlah?.takeIf { it.isNotBlank() },
                                    item.satuan?.takeIf { it.isNotBlank() }
                                ).joinToString(" ")

                                Text(
                                    text = if (takaran.isNotBlank()) "${item.namaBahan} — $takaran" else item.namaBahan,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!item.catatan.isNullOrBlank()) {
                                    Text(
                                        text = item.catatan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                }
                            }

                            if (isOwner) {
                                IconButton(onClick = { onEdit(item) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Ubah ${item.namaBahan}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDelete(item) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus ${item.namaBahan}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SaveToCollectionDialog(
    collectionState: CollectionUiState,
    onDismiss: () -> Unit,
    onSelectCollection: (Int) -> Unit,
    onCreateNewCollection: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Simpan ke Koleksi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when {
                    collectionState.isLoading && collectionState.collections.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    }

                    collectionState.collections.isEmpty() -> {
                        Text(
                            text = "Anda belum memiliki koleksi.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    else -> {
                        collectionState.collections.forEach { col ->
                            OutlinedButton(
                                onClick = { onSelectCollection(col.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${col.nama} (${col.recipeCount})")
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onCreateNewCollection,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Buat Koleksi Baru")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
