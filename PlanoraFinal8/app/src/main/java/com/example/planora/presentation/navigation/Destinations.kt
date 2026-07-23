package com.example.planora.presentation.navigation

sealed class Destination(val route: String) {
    data object Home : Destination("home")
    data object Plans : Destination("plans")
    data object Calendar : Destination("calendar")
    data object Search : Destination("search")
    data object Insights : Destination("insights")
    data object PlanProgress : Destination("plan/{planId}/progress") { fun route(id: Long) = "plan/$id/progress" }
    data object Tools : Destination("tools")
    data object Settings : Destination("settings")
    data object CreatePlan : Destination("plan/create")
    data object EditPlan : Destination("plan/{planId}/edit") { fun route(id: Long) = "plan/$id/edit" }
    data object PlanDetail : Destination("plan/{planId}") { fun route(id: Long) = "plan/$id" }
}
