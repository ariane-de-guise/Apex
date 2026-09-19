package cstjean.mobile2.mobile2_tp1.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cstjean.mobile2.mobile2_tp1.ui.components.FakeSessions
import cstjean.mobile2.mobile2_tp1.ui.navigation.DashboardRoute
import cstjean.mobile2.mobile2_tp1.ui.navigation.NextSessionRoute
import cstjean.mobile2.mobile2_tp1.ui.screens.CompleteDashboardScreen
import cstjean.mobile2.mobile2_tp1.ui.theme.details.CompleteTrainingDetail


@Composable
fun Mobile2Tp1App() {
    val navController = rememberNavController()
    Scaffold()
    { innerPadding ->
        Mobile2Tp1NavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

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
                            idTraining = session.training.id
                        )
                    )
                }
            )
        }
        composable<NextSessionRoute> { backStackEntry ->
            val route: NextSessionRoute = backStackEntry.toRoute()
            val session = FakeSessions.fullSessions.first { it.training.id == route.idTraining }
            CompleteTrainingDetail(session = session)
        }
    }
}