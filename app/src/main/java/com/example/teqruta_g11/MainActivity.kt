package com.example.teqruta_g11

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.teqruta_g11.navigation.NavigationEvent
import com.example.teqruta_g11.navigation.Screen
import com.example.teqruta_g11.ui.screens.DetalleRutaScreen
import com.example.teqruta_g11.ui.screens.LoginScreen
import com.example.teqruta_g11.ui.screens.PanelAdminScreen
import com.example.teqruta_g11.ui.screens.PanelTrabajadorScreen
import com.example.teqruta_g11.ui.screens.ResumenTrasladoScreen
import com.example.teqruta_g11.ui.theme.TeqRutaTheme
import com.example.teqruta_g11.viewmodel.MainViewModel
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.flow.collectLatest

/**
 * Actividad principal de la solución TeqRuta (TEQMED SpA).
 * Orquesta la inicialización de Jetpack Compose, el tema Material 3, los ViewModels compartidos
 * y la navegación desacoplada basada en roles mediante NavHost y LaunchedEffect.
 *
 * Flujo de navegación refactorizado:
 * - Punto de entrada único obligatorio: Screen.Login ("login_page").
 * - Bifurcación según rol autenticado:
 *     - "TRABAJADOR": PanelTrabajadorScreen (Flujo simple, rápido y enfocado en ruta).
 *     - "ADMIN": PanelAdminScreen (Flujo estructurado, adaptativo, multi-módulo).
 * - Pantallas de soporte: ResumenTrasladoScreen y DetalleRutaScreen.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TeqRutaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Instancias de ViewModels compartidos (Guía 10 y Guía 11 MVVM)
                    val mainViewModel: MainViewModel = viewModel()
                    val teqRutaViewModel: TeqRutaViewModel = viewModel()

                    // Escucha centralizada y reactiva de eventos de navegación (Guía 10)
                    LaunchedEffect(Unit) {
                        mainViewModel.navigationEvents.collectLatest { evento ->
                            when (evento) {
                                is NavigationEvent.NavigateTo -> {
                                    val rutaDestino = when (val pantalla = evento.route) {
                                        is Screen.Detail -> pantalla.buildRoute()
                                        else -> pantalla.route
                                    }
                                    navController.navigate(rutaDestino) {
                                        evento.popUpToRoute?.let { rutaPop ->
                                            popUpTo(rutaPop.route) {
                                                inclusive = evento.inclusive
                                            }
                                        }
                                        launchSingleTop = evento.singleTop
                                    }
                                }
                                is NavigationEvent.PopBackStack -> {
                                    navController.popBackStack()
                                }
                                is NavigationEvent.NavigateUp -> {
                                    navController.navigateUp()
                                }
                            }
                        }
                    }

                    // Grafo de Navegación NavHost: startDestination obligatorio en Screen.Login.route
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.route
                    ) {
                        // 1. Ventana de Login Inicial y Autenticación Asíncrona (Punto de entrada obligatorio)
                        composable(route = Screen.Login.route) {
                            LoginScreen(
                                viewModel = teqRutaViewModel,
                                mainViewModel = mainViewModel,
                                onNavigateToTrabajador = {
                                    mainViewModel.navigateTo(
                                        screen = Screen.PanelTrabajador,
                                        popUpToRoute = Screen.Login,
                                        inclusive = true
                                    )
                                },
                                onNavigateToAdmin = {
                                    mainViewModel.navigateTo(
                                        screen = Screen.PanelAdmin,
                                        popUpToRoute = Screen.Login,
                                        inclusive = true
                                    )
                                }
                            )
                        }

                        // 2. Panel del Trabajador / Técnico en Terreno (Simple, Rápido y enfocado en ruta)
                        composable(route = Screen.PanelTrabajador.route) {
                            PanelTrabajadorScreen(
                                viewModel = teqRutaViewModel,
                                onCerrarSesion = {
                                    teqRutaViewModel.cerrarSesion()
                                    mainViewModel.navigateTo(
                                        screen = Screen.Login,
                                        popUpToRoute = Screen.PanelTrabajador,
                                        inclusive = true
                                    )
                                },
                                onNavigateToResumen = {
                                    mainViewModel.navigateTo(Screen.ResumenTraslado)
                                }
                            )
                        }

                        // 3. Panel del Administrador (Completo, Estructurado y Adaptativo)
                        composable(route = Screen.PanelAdmin.route) {
                            PanelAdminScreen(
                                viewModel = teqRutaViewModel,
                                onCerrarSesion = {
                                    teqRutaViewModel.cerrarSesion()
                                    mainViewModel.navigateTo(
                                        screen = Screen.Login,
                                        popUpToRoute = Screen.PanelAdmin,
                                        inclusive = true
                                    )
                                },
                                onNavigateToDetalle = { itemId ->
                                    mainViewModel.navigateTo(Screen.Detail(itemId))
                                }
                            )
                        }

                        // 4. Pantalla de Resumen de Traslado y Desglose Financiero Auditable
                        composable(route = Screen.ResumenTraslado.route) {
                            ResumenTrasladoScreen(
                                viewModel = teqRutaViewModel,
                                onNavigateBack = { mainViewModel.navigateBack() },
                                onNavigateHome = {
                                    mainViewModel.navigateTo(
                                        screen = Screen.PanelTrabajador,
                                        popUpToRoute = Screen.PanelTrabajador,
                                        inclusive = false
                                    )
                                }
                            )
                        }

                        // 5. Detalle de Ruta con Ficha Completa y Fotografía de Evidencia
                        composable(
                            route = Screen.Detail("").route,
                            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                            DetalleRutaScreen(
                                itemId = itemId,
                                viewModel = teqRutaViewModel,
                                onNavigateBack = { mainViewModel.navigateBack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
