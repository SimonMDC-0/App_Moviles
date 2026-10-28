package com.example.teqruta_g11.navigation

/**
 * Modela los posibles eventos de navegación que pueden ser emitidos
 * de forma reactiva y centralizada desde los ViewModels hacia la UI (Guía 10).
 */
sealed class NavigationEvent {
    data class NavigateTo(
        val route: Screen,
        val popUpToRoute: Screen? = null,
        val inclusive: Boolean = false,
        val singleTop: Boolean = false
    ) : NavigationEvent()

    data object PopBackStack : NavigationEvent()
    data object NavigateUp : NavigationEvent()
}
