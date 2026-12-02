package com.resepku.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.resepku.app.navigation.Routes
import com.resepku.app.ui.auth.AuthViewModel
import com.resepku.app.ui.category.CategoryListScreen
import com.resepku.app.ui.category.CategoryViewModel

private data class BottomTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTabItem(Routes.TAB_BERANDA, "Beranda", Icons.Default.Home),
    BottomTabItem(Routes.TAB_KATEGORI, "Kategori", Icons.Default.Category),
    BottomTabItem(Routes.TAB_PROFIL, "Profil", Icons.Default.Person)
)

/**
 * HomeScreen — kerangka navigasi utama dengan Scaffold + NavigationBar (3 tab).
 * Memakai nested NavHost untuk berpindah antar tab Beranda, Kategori, dan Profil.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    categoryViewModel: CategoryViewModel,
    onAddCategory: () -> Unit,
    onEditCategory: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.TAB_BERANDA

    val isAdmin by authViewModel.isAdmin.collectAsState()
    val namaUser by authViewModel.namaUser.collectAsState(initial = null)
    val categoryUiState by categoryViewModel.uiState.collectAsState()

    // Sinkronkan profil & muat kategori saat masuk ke layar utama
    LaunchedEffect(Unit) {
        authViewModel.syncProfileIfNeeded()
        categoryViewModel.loadCategories()
    }

    val topBarTitle = when (currentRoute) {
        Routes.TAB_KATEGORI -> "Kategori"
        Routes.TAB_PROFIL   -> "Profil"
        else                -> "ResepKu"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(topBarTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            tabNavController.navigate(tab.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.TAB_BERANDA,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.TAB_BERANDA) {
                BerandaPlaceholder(
                    namaUser = namaUser ?: "Pengguna",
                    isAdmin = isAdmin,
                    totalKategori = categoryUiState.categories.size
                )
            }

            composable(Routes.TAB_KATEGORI) {
                CategoryListScreen(
                    viewModel = categoryViewModel,
                    isAdmin = isAdmin,
                    onAddCategory = onAddCategory,
                    onEditCategory = onEditCategory
                )
            }

            composable(Routes.TAB_PROFIL) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Halaman Profil segera dimuat...")
                }
            }
        }
    }
}

@Composable
private fun BerandaPlaceholder(
    namaUser: String,
    isAdmin: Boolean,
    totalKategori: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Halo, $namaUser",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        SuggestionChip(
            onClick = {},
            label = { Text(if (isAdmin) "Admin" else "User") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ringkasan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Jumlah kategori tersedia: $totalKategori",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Resep segera hadir",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Fitur jelajah dan kelola resep akan tersedia pada tahap berikutnya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
