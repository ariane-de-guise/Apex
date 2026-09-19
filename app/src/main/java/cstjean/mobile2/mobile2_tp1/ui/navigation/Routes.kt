package cstjean.mobile2.mobile2_tp1.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data class NextSessionRoute(val idTraining: Int)

@Serializable
object DashboardRoute

@Serializable
data class CompleteTrainingDetailRoute(val idTraining: Int)