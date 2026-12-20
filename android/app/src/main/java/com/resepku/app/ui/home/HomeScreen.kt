package com.resepku.app.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.resepku.app.navigation.Routes
import com.resepku.app.ui.auth.AuthViewModel
import com.resepku.app.ui.category.CategoryListScreen
import com.resepku.app.ui.category.CategoryViewModel
import com.resepku.app.ui.collection.CollectionListScreen
import com.resepku.app.ui.collection.CollectionViewModel
import com.resepku.app.ui.profile.ProfileScreen
import com.resepku.app.ui.recipe.RecipeListScreen
import com.resepku.app.ui.recipe.RecipeViewModel
import com.resepku.app.ui.user.UserListScreen
import com.resepku.app.ui.user.UserViewModel

private data class BottomTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val baseTabs = listOf(
    BottomTabItem(Routes.TAB_BERANDA, "Beranda", Icons.Default.Home),
    BottomTabItem(Routes.TAB_KOLEKSI, "Koleksi", Icons.Default.Bookmark),
    BottomTabItem(Routes.TAB_KATEGORI, "Kategori", Icons.Default.Category)
)

private val adminUsersTab = BottomTabItem(Routes.TAB_PENGGUNA, "Pengguna", Icons.Default.Group)
private val profileTab    = BottomTabItem(Routes.TAB_PROFIL, "Profil", Icons.Default.Person)

/**
 * HomeScreen — kerangka navigasi utama dengan Scaffold + NavigationBar.
 * Tab Pengguna hanya ditampilkan untuk Admin.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    categoryViewModel: CategoryViewModel,
    recipeViewModel: RecipeViewModel,
    collectionViewModel: CollectionViewModel,
    userViewModel: UserViewModel,
    onAddCategory: () -> Unit,
    onEditCategory: (Int) -> Unit,
    onRecipeClick: (Int) -> Unit,
    onAddRecipe: () -> Unit,
    onCollectionClick: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.TAB_BERANDA

    val isAdmin by authViewModel.isAdmin.collectAsState()
    val currentUserId by authViewModel.currentUserId.collectAsState()
    val namaUser by authViewModel.namaUser.collectAsState(initial = null)

    val visibleTabs = remember(isAdmin) {
        if (isAdmin) baseTabs + adminUsersTab + profileTab else baseTabs + profileTab
    }

    // Sinkronkan profil & muat data awal saat masuk ke layar utama
    LaunchedEffect(Unit) {
        authViewModel.syncProfileIfNeeded()
        categoryViewModel.loadCategories()
        recipeViewModel.loadInitial()
        collectionViewModel.loadCollections()
    }

    LaunchedEffect(isAdmin) {
        if (isAdmin) {
            userViewModel.loadUsers()
        }
    }

    val topBarTitle = when (currentRoute) {
        Routes.TAB_KOLEKSI  -> "Koleksi Saya"
        Routes.TAB_KATEGORI -> "Kategori"
        Routes.TAB_PENGGUNA -> "Manajemen Pengguna"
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
                visibleTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (tab.route == Routes.TAB_BERANDA) {
                                recipeViewModel.loadCategories()
                            }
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
                RecipeListScreen(
                    namaUser = namaUser ?: "Pengguna",
                    isAdmin = isAdmin,
                    viewModel = recipeViewModel,
                    onRecipeClick = onRecipeClick,
                    onAddRecipe = onAddRecipe
                )
            }

            composable(Routes.TAB_KOLEKSI) {
                CollectionListScreen(
                    viewModel = collectionViewModel,
                    onCollectionClick = onCollectionClick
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

            composable(Routes.TAB_PENGGUNA) {
                if (isAdmin) {
                    UserListScreen(
                        viewModel = userViewModel,
                        currentUserId = currentUserId
                    )
                }
            }

            composable(Routes.TAB_PROFIL) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onLogout = onLogout
                )
            }
        }
    }
}
