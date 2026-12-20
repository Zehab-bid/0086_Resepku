package com.resepku.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.resepku.app.ui.auth.AuthViewModel
import com.resepku.app.ui.auth.LoginScreen
import com.resepku.app.ui.auth.RegisterScreen
import com.resepku.app.ui.category.CategoryFormScreen
import com.resepku.app.ui.category.CategoryViewModel
import com.resepku.app.ui.collection.CollectionDetailScreen
import com.resepku.app.ui.collection.CollectionViewModel
import com.resepku.app.ui.home.HomeScreen
import com.resepku.app.ui.recipe.IngredientViewModel
import com.resepku.app.ui.recipe.RecipeDetailScreen
import com.resepku.app.ui.recipe.RecipeFormScreen
import com.resepku.app.ui.recipe.RecipeViewModel
import com.resepku.app.ui.user.UserViewModel

/**
 * AppNavGraph — graf navigasi utama aplikasi.
 *
 * Mengamati status login secara reaktif dari AuthViewModel:
 * jika token dihapus (logout atau refresh token gagal di TokenAuthenticator),
 * pengguna otomatis diarahkan kembali ke Login dari layar mana pun.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = viewModel()
    val categoryViewModel: CategoryViewModel = viewModel()
    val recipeViewModel: RecipeViewModel = viewModel()
    val ingredientViewModel: IngredientViewModel = viewModel()
    val collectionViewModel: CollectionViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val isLoggedIn by authViewModel.isLoggedInState.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState()
    val currentUserId by authViewModel.currentUserId.collectAsState()

    // Tunggu sampai status sesi terbaca dari DataStore
    val loggedInSnapshot = isLoggedIn ?: return
    val initialStartDest = remember {
        if (loggedInSnapshot) Routes.HOME else Routes.LOGIN
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Jika sesi berakhir dari layar mana pun (logout / gagal refresh token), kembali ke Login
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn == false &&
            currentRoute != null &&
            currentRoute != Routes.LOGIN &&
            currentRoute != Routes.REGISTER
        ) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialStartDest
    ) {
        // ===== Login =====
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        // ===== Register =====
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // ===== Home (Bottom Navigation 3 Tab) =====
        composable(Routes.HOME) {
            HomeScreen(
                authViewModel = authViewModel,
                categoryViewModel = categoryViewModel,
                recipeViewModel = recipeViewModel,
                collectionViewModel = collectionViewModel,
                userViewModel = userViewModel,
                onAddCategory = {
                    navController.navigate(Routes.categoryForm())
                },
                onEditCategory = { categoryId ->
                    navController.navigate(Routes.categoryForm(categoryId))
                },
                onRecipeClick = { recipeId ->
                    navController.navigate(Routes.recipeDetail(recipeId))
                },
                onAddRecipe = {
                    navController.navigate(Routes.recipeForm())
                },
                onCollectionClick = { collectionId ->
                    navController.navigate(Routes.collectionDetail(collectionId))
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ===== Form Tambah / Ubah Kategori (khusus admin) =====
        composable(
            route = Routes.CATEGORY_FORM_PATTERN,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val rawId = entry.arguments?.getInt("id") ?: -1
            val categoryId = if (rawId > 0) rawId else null

            CategoryFormScreen(
                categoryId = categoryId,
                viewModel = categoryViewModel,
                onBack = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        // ===== Detail Resep =====
        composable(
            route = Routes.RECIPE_DETAIL_PATTERN,
            arguments = listOf(
                navArgument("id") { type = NavType.IntType }
            )
        ) { entry ->
            val recipeId = entry.arguments?.getInt("id") ?: 0
            RecipeDetailScreen(
                recipeId = recipeId,
                currentUserId = currentUserId,
                isAdmin = isAdmin,
                viewModel = recipeViewModel,
                ingredientViewModel = ingredientViewModel,
                collectionViewModel = collectionViewModel,
                onBack = { navController.popBackStack() },
                onEditRecipe = { id ->
                    navController.navigate(Routes.recipeForm(id))
                }
            )
        }

        // ===== Form Tambah / Ubah Resep =====
        composable(
            route = Routes.RECIPE_FORM_PATTERN,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val rawId = entry.arguments?.getInt("id") ?: -1
            val recipeId = if (rawId > 0) rawId else null

            RecipeFormScreen(
                recipeId = recipeId,
                viewModel = recipeViewModel,
                onBack = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        // ===== Detail Koleksi =====
        composable(
            route = Routes.COLLECTION_DETAIL_PATTERN,
            arguments = listOf(
                navArgument("id") { type = NavType.IntType }
            )
        ) { entry ->
            val collectionId = entry.arguments?.getInt("id") ?: 0
            CollectionDetailScreen(
                collectionId = collectionId,
                viewModel = collectionViewModel,
                onBack = { navController.popBackStack() },
                onRecipeClick = { recipeId ->
                    navController.navigate(Routes.recipeDetail(recipeId))
                }
            )
        }
    }
}
