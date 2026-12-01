package cstjean.mobile2.mobile2_tp1.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import cstjean.mobile2.mobile2_tp1.MyApplication
import cstjean.mobile2.mobile2_tp1.ui.components.AppBottomNavigationBar
import cstjean.mobile2.mobile2_tp1.ui.components.BottomNavDestination
import cstjean.mobile2.mobile2_tp1.ui.navigation.CreateExerciseRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.DEEP_LINK_SESSION
import cstjean.mobile2.mobile2_tp1.ui.navigation.DashboardRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.EditSessionRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.ExerciseDetailRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.NextSessionRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.SessionListRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.WorkoutRoute
import cstjean.mobile2.mobile2_tp1.ui.screens.CompleteDashboardScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.ExerciseDetailScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.FormScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.SessionDetailScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.SessionListScreen
import cstjean.mobile2.mobile2_tp1.ui.screens.WorkoutScreen
import cstjean.mobile2.mobile2_tp1.viewmodel.ExerciseDetailViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.ExerciseSearchViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionDetailsViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionExerciseViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionListViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.WorkoutViewModel
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.navigation.SettingsRoute
import cstjean.mobile2.mobile2_tp1.ui.screens.SettingScreen


/**
 * Point d'entrée de l'interface de l'application. Met en place la barre de
 * navigation inférieure partagée (Entraînements / Accueil / Créer / Paramètres) ainsi que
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
                    currentDestination?.hasRoute<CreateExerciseRoute>() == true ->
                        BottomNavDestination.CREATE
                    currentDestination?.hasRoute<SettingsRoute>() == true ->
                        BottomNavDestination.SETTINGS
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
                    navController.navigate(CreateExerciseRoute){
                        popUpTo<DashboardRoute>()
                        launchSingleTop = true
                    }
                },
                onSettingsClick = {
                    navController.navigate(SettingsRoute){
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
    // Repository Room fourni par la classe Application, injecté aux ViewModels
    val context = LocalContext.current
    val app = context.applicationContext as MyApplication
    val repository = app.repository

    NavHost(
        navController = navController,
        startDestination = DashboardRoute,
        modifier = modifier
    ) {
        composable<DashboardRoute> {
            CompleteDashboardScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { SessionViewModel(repository) }
                }),
                onSessionClick = { session ->
                    // Musculation : écran pour cocher les exercices; sinon, la fiche détaillée
                    if (session.type == TypeActivity.MUSCILATION) {
                        navController.navigate(WorkoutRoute(idSession = session.id))
                    } else {
                        navController.navigate(NextSessionRoute(idSession = session.id))
                    }
                },
                // « Voir la fiche » de la suggestion : toujours la fiche détaillée
                onSuggestionClick = { session ->
                    navController.navigate(NextSessionRoute(idSession = session.id))
                }
            )
        }
        composable<WorkoutRoute> { backStackEntry ->
            val route: WorkoutRoute = backStackEntry.toRoute()
            WorkoutScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { WorkoutViewModel(repository, route.idSession) }
                }),
                onBackClick = { navController.popBackStack() },
                onEditClick = { navController.navigate(EditSessionRoute(idSession = route.idSession)) },
                onExerciseClick = { exercise ->
                    navController.navigate(
                        ExerciseDetailRoute(idSession = route.idSession, idExercise = exercise.id)
                    )
                }
            )
        }
        composable<ExerciseDetailRoute> { backStackEntry ->
            val route: ExerciseDetailRoute = backStackEntry.toRoute()
            ExerciseDetailScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { ExerciseDetailViewModel(repository, route.idSession, route.idExercise) }
                }),
                onBackClick = { navController.popBackStack() }
            )
        }
        // Le lien profond app://session/{idSession} (notification de rappel) ouvre aussi la fiche
        composable<NextSessionRoute>(
            deepLinks = listOf(navDeepLink<NextSessionRoute>(basePath = DEEP_LINK_SESSION))
        ) { backStackEntry ->
            val route: NextSessionRoute = backStackEntry.toRoute()
            SessionDetailScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { SessionDetailsViewModel(repository, route.idSession) }
                }),
                onBackClick = { navController.popBackStack() },
                onEditClick = { navController.navigate(EditSessionRoute(idSession = route.idSession)) }
            )
        }
        composable<EditSessionRoute> { backStackEntry ->
            val route: EditSessionRoute = backStackEntry.toRoute()
            FormScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { SessionExerciseViewModel(repository, route.idSession) }
                }),
                searchViewModel = viewModel(factory = viewModelFactory {
                    initializer { ExerciseSearchViewModel(repository) }
                }),
                isEditing = true,
                onSaveSuccess = { navController.popBackStack() }
            )
        }
        composable<SessionListRoute> {
            SessionListScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { SessionListViewModel(repository) }
                }),
                onSessionClick = { session ->
                    navController.navigate(
                        NextSessionRoute(idSession = session.id)
                    )
                },
                onCreateSessionClick = {
                    navController.navigate(CreateExerciseRoute) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<CreateExerciseRoute> {
            FormScreen(
                viewModel = viewModel(factory = viewModelFactory {
                    initializer { SessionExerciseViewModel(repository) }
                }),
                searchViewModel = viewModel(factory = viewModelFactory {
                    initializer { ExerciseSearchViewModel(repository) }
                }),
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }
        composable<SettingsRoute> {
            SettingScreen()
        }
    }
}