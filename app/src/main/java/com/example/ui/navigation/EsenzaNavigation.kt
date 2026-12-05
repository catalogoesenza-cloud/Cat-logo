package com.example.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.data.model.EcosystemCompany
import com.example.data.model.ProductUniverse
import com.example.ui.components.AdminScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TrainingScreen
import com.example.ui.state.AppTab
import com.example.ui.state.EsenzaUiState
import com.example.ui.state.EsenzaViewModel
import com.google.firebase.auth.FirebaseUser

object EsenzaRoutes {
    const val HOME = "home"
    const val FRAGRANCE_CATALOG = "catalog"
    const val TRAINING = "training"
    const val ORDERS = "orders"
    const val ADMIN_PANEL = "admin"
    const val PROFILE = "profile"
}

fun AppTab.toRoute(): String = when (this) {
    AppTab.HOME -> EsenzaRoutes.HOME
    AppTab.CATALOG -> EsenzaRoutes.FRAGRANCE_CATALOG
    AppTab.TRAINING -> EsenzaRoutes.TRAINING
    AppTab.ORDERS -> EsenzaRoutes.ORDERS
}

fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavHostController.navigateToFragranceCatalog(
    viewModel: EsenzaViewModel,
    universe: ProductUniverse? = ProductUniverse.FRAGRANCE,
) {
    viewModel.selectUniverseFilter(universe, favoritesOnly = false)
    navigateTopLevel(EsenzaRoutes.FRAGRANCE_CATALOG)
}

fun NavHostController.navigateToAdminPanel() {
    navigateTopLevel(EsenzaRoutes.ADMIN_PANEL)
}

fun NavHostController.navigateToProfile() {
    navigateTopLevel(EsenzaRoutes.PROFILE)
}

fun NavHostController.toggleCatalogAndAdmin(
    currentRoute: String?,
    viewModel: EsenzaViewModel,
) {
    if (currentRoute == EsenzaRoutes.ADMIN_PANEL) {
        navigateToFragranceCatalog(viewModel, ProductUniverse.FRAGRANCE)
    } else {
        navigateToAdminPanel()
    }
}

@Composable
fun EsenzaNavHost(
    navController: NavHostController,
    state: EsenzaUiState,
    viewModel: EsenzaViewModel,
    currentUser: FirebaseUser?,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = EsenzaRoutes.HOME,
        enterTransition = { fadeIn(animationSpec = tween(220)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) },
        modifier = modifier,
    ) {
        composable(EsenzaRoutes.HOME) {
            HomeScreen(
                state = state,
                viewModel = viewModel,
                isAuthenticated = currentUser != null,
                onExploreCatalog = { universe ->
                    navController.navigateToFragranceCatalog(viewModel, universe)
                },
                onOpenTraining = {
                    navController.navigateTopLevel(EsenzaRoutes.TRAINING)
                },
                onOpenAdmin = {
                    navController.navigateToAdminPanel()
                },
            )
        }

        composable(EsenzaRoutes.FRAGRANCE_CATALOG) {
            CatalogScreen(
                state = state,
                viewModel = viewModel,
                onOpenAdmin = {
                    navController.navigateToAdminPanel()
                },
            )
        }

        composable(EsenzaRoutes.TRAINING) {
            TrainingScreen(
                state = state,
                viewModel = viewModel,
            )
        }

        composable(EsenzaRoutes.ORDERS) {
            OrdersScreen(
                state = state,
                viewModel = viewModel,
                currentUser = currentUser,
                onExploreCatalog = {
                    navController.navigateToFragranceCatalog(viewModel, null)
                },
                onOpenProfile = {
                    navController.navigateToProfile()
                },
            )
        }

        composable(EsenzaRoutes.ADMIN_PANEL) {
            AdminScreen(
                state = state,
                viewModel = viewModel,
                onGoToFragranceCatalog = {
                    navController.navigateToFragranceCatalog(viewModel, ProductUniverse.FRAGRANCE)
                },
                onOpenEcosystemPublicView = { company ->
                    when (company) {
                        EcosystemCompany.WIDAX_PERFORMANCE -> navController.navigateTopLevel(EsenzaRoutes.TRAINING)
                        EcosystemCompany.DRAKO -> navController.navigateToFragranceCatalog(viewModel, ProductUniverse.SUPPLEMENT)
                        EcosystemCompany.ESENZA -> navController.navigateToFragranceCatalog(viewModel, ProductUniverse.FRAGRANCE)
                        EcosystemCompany.ALL -> navController.navigateToFragranceCatalog(viewModel, null)
                    }
                },
                onLockAndExit = {
                    viewModel.closeAdmin(lock = true)
                    navController.navigateToFragranceCatalog(viewModel, ProductUniverse.FRAGRANCE)
                },
            )
        }

        composable(EsenzaRoutes.PROFILE) {
            ProfileScreen(
                state = state,
                viewModel = viewModel,
                currentUser = currentUser,
                onSignOut = onSignOut,
                onExploreCatalog = {
                    navController.navigateToFragranceCatalog(viewModel, null)
                },
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigateTopLevel(EsenzaRoutes.HOME)
                    }
                },
            )
        }
    }
}
