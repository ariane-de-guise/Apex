package cstjean.mobile2.mobile2_tp1.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cstjean.mobile2.mobile2_tp1.ui.components.AppBottomNavigationBar
import cstjean.mobile2.mobile2_tp1.ui.components.BottomNavDestination
import cstjean.mobile2.mobile2_tp1.ui.navigation.CreateTrainingRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.DashboardRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.NextSessionRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.SessionListRoute
import cstjean.mobile2.mobile2_tp1.ui.screens.CompleteDashboardScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.FormScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.SessionDetailScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.SessionListScreen


/**
 * Point d'entrée de l'interface de l'application. Met en place la barre de
 * navigation inférieure partagée (Entraînements / Accueil / Créer) ainsi que
 * le graphe de navigation de l'application.
 */
@Composable
fun Mobile2Tp1App() {
    val navController = rememberNavController()
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AppBottomNavigationBar(
                selected = when {
                    currentDestination?.hasRoute<DashboardRoute>() == true ->
                        BottomNavDestination.DASHBOARD
                    currentDestination?.hasRoute<SessionListRoute>() == true ->
                        BottomNavDestination.LIST
                    currentDestination?.hasRoute<CreateTrainingRoute>() == true ->
                        BottomNavDestination.CREATE
                    else -> null
                },
                onListClick = {
                    navController.navigate(SessionListRoute) {
                        popUpTo<DashboardRoute>()
                        launchSingleTop = true
                    }
                },
                onDashboardClick = {
                    navController.navigate(DashboardRoute) {
                        popUpTo<DashboardRoute> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onCreateClick = {
                    navController.navigate(CreateTrainingRoute){
                        popUpTo<DashboardRoute>()
                        launchSingleTop = true
                    }
                }
            )
        }
    ) { innerPadding ->
        Mobile2Tp1NavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

/**
 * Définit le graphe de navigation de l'application, associant chaque route à
 * son écran correspondant.
 *
 * @param navController Contrôleur de navigation utilisé pour définir le graphe.
 * @param modifier Modificateur appliqué au [NavHost].
 */
@Composable
private fun Mobile2Tp1NavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DashboardRoute,
        modifier = modifier
    ) {
        composable<DashboardRoute> {
            CompleteDashboardScreen(
                onNextSessionClick = { session ->
                    navController.navigate(
                        NextSessionRoute(
                            idSession = session.id
                        )
                    )
                },
                onAllTrainingsClick = {
                    navController.navigate(SessionListRoute) {
                        launchSingleTop = true
                    }
                },
                onCreateSessionClick = {
                    navController.navigate(CreateTrainingRoute) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<NextSessionRoute> { backStackEntry ->
            val route: NextSessionRoute = backStackEntry.toRoute()
            SessionDetailScreen(
                idSession = route.idSession,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable<SessionListRoute> {
            SessionListScreen(
                onSessionClick = { session ->
                    navController.navigate(
                        NextSessionRoute(idSession = session.id)
                    )
                },
                onCreateSessionClick = {
                    navController.navigate(CreateTrainingRoute) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<CreateTrainingRoute> {
            FormScreen(
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}