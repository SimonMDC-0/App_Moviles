package com.example.teqruta_g11.navigation

/**
 * Jerarquía tipo-safe de rutas para la navegación en Jetpack Compose (Guía 10).
 * Refactorizada para separar los flujos en Login, Panel Trabajador y Panel Administrador.
 */
sealed class Screen(val route: String) {
    // Ventana de autenticación obligatoria inicial
    data object Login : Screen(route = "login_page")

    // Flujo del Técnico de Servicio en Terreno (Simple, Rápido, 3 Tabs)
    data object PanelTrabajador : Screen(route = "panel_trabajador_page")

    // Flujo del Administrador / Jefatura (Estructurado, Adaptativo, Multi-módulo)
    data object PanelAdmin : Screen(route = "panel_admin_page")

    // Resumen auditable de traslado
    data object ResumenTraslado : Screen(route = "resumen_page")

    // Detalle de traslado con evidencia fotográfica
    data class Detail(val itemId: String) : Screen(route = "detail_page/{itemId}") {
        fun buildRoute(): String = "detail_page/$itemId"
    }

    // Rutas auxiliares compatibles
    data object Home : Screen(route = "login_page")
    data object RegistroTraslado : Screen(route = "panel_trabajador_page")
    data object ValidacionJefe : Screen(route = "panel_admin_page")
    data object ReporteFinanzas : Screen(route = "panel_admin_page")
    data object MantenedorAdmin : Screen(route = "panel_admin_page")
    data object Profile : Screen(route = "panel_trabajador_page")
}
