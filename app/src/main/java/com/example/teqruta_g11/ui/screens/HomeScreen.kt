package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teqruta_g11.navigation.Screen
import com.example.teqruta_g11.ui.theme.TeqRutaTheme
import com.example.teqruta_g11.ui.utils.obtenerWindowSizeClass
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.launch

/**
 * Pantalla principal adaptativa según el ancho de pantalla (Guía 9)
 * e integrando menú lateral ModalNavigationDrawer, TopAppBar y NavigationBar (Guías 8 y 10).
 */
@Composable
fun HomeScreen(
    viewModel: TeqRutaViewModel,
    onNavigateTo: (Screen) -> Unit,
    onAbrirPanel: (Int) -> Unit
) {
    val windowSizeClass = obtenerWindowSizeClass()

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> {
            HomeScreenCompacta(
                viewModel = viewModel,
                onNavigateTo = onNavigateTo,
                onAbrirPanel = onAbrirPanel
            )
        }
        WindowWidthSizeClass.Medium -> {
            HomeScreenMediana(
                viewModel = viewModel,
                onNavigateTo = onNavigateTo,
                onAbrirPanel = onAbrirPanel
            )
        }
        WindowWidthSizeClass.Expanded -> {
            HomeScreenExpandida(
                viewModel = viewModel,
                onNavigateTo = onNavigateTo,
                onAbrirPanel = onAbrirPanel
            )
        }
        else -> {
            HomeScreenCompacta(
                viewModel = viewModel,
                onNavigateTo = onNavigateTo,
                onAbrirPanel = onAbrirPanel
            )
        }
    }
}

/**
 * Versión compacta para teléfonos móviles estándar en posición vertical.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenCompacta(
    viewModel: TeqRutaViewModel? = null,
    onNavigateTo: (Screen) -> Unit = {},
    onAbrirPanel: (Int) -> Unit = {}
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val traslados = viewModel?.traslados?.collectAsState()?.value ?: emptyList()
    val pendientes = traslados.count { !it.validadoPorJefe }
    val modoOffline = viewModel?.modoOfflineActivo?.collectAsState()?.value ?: false

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "TEQMED SpA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Text(
                    text = "TeqRuta – Traslados en Terreno",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Inicio") },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                    label = { Text("Registrar Traslado (Técnico)") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigateTo(Screen.RegistroTraslado)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.AssignmentLate, contentDescription = null) },
                    label = { Text("Validación (Jefe Servicio)") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onAbrirPanel(0)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
                    label = { Text("Costos y Rentabilidad (Finanzas)") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onAbrirPanel(1)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Mantenedores (Administrador)") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onAbrirPanel(2)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Mi Perfil / Modo Offline") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigateTo(Screen.Profile)
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("TeqRuta – TEQMED SpA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Región del Biobío", style = MaterialTheme.typography.bodySmall)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú Principal")
                        }
                    },
                    actions = {
                        IconButton(onClick = { onNavigateTo(Screen.Profile) }) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Mi Perfil")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = true,
                        onClick = { /* Ya en Inicio */ },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { onNavigateTo(Screen.RegistroTraslado) },
                        icon = { Icon(Icons.Default.AddLocation, contentDescription = "Traslado") },
                        label = { Text("Traslado") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { onNavigateTo(Screen.Profile) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                        label = { Text("Perfil") }
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Banner de Estado Operativo
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (modoOffline) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (modoOffline) Icons.Default.CloudOff else Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = if (modoOffline) Color(0xFFE65100) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (modoOffline) "Modo Terreno Offline Activo (8h)" else "Conectado a Central TEQMED",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (modoOffline) Color(0xFFE65100) else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (modoOffline) "Almacenando traslados localmente sin pérdida de datos." else "Sede Concepción | Cobertura Chillán, Los Ángeles, Temuco",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (modoOffline) Color(0xFFE65100) else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Text(
                    text = "Módulos de Gestión por Perfil",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Tarjeta 1: Técnico de Servicio
                ModuloCard(
                    titulo = "1. Registro de Traslado en Terreno",
                    subtitulo = "Registrar salida y llegada a clínica/hospital entre visitas",
                    icono = Icons.Default.DirectionsCar,
                    accionTexto = "Nuevo Traslado",
                    onClick = { onNavigateTo(Screen.RegistroTraslado) }
                )

                // Tarjeta 2: Jefe de Servicio Técnico
                ModuloCard(
                    titulo = "2. Jefatura de Servicio Técnico",
                    subtitulo = "Validación de traslados y control de desviaciones ($pendientes pendientes)",
                    icono = Icons.Default.AssignmentLate,
                    accionTexto = "Validar Traslados",
                    onClick = { onAbrirPanel(0) }
                )

                // Tarjeta 3: Gerencia y Finanzas
                ModuloCard(
                    titulo = "3. Gerencia y Finanzas",
                    subtitulo = "Consulta de costos reales y rentabilidad por cliente y vehículo",
                    icono = Icons.Default.MonetizationOn,
                    accionTexto = "Ver Reportes",
                    onClick = { onAbrirPanel(1) }
                )

                // Tarjeta 4: Administrador del Sistema
                ModuloCard(
                    titulo = "4. Administrador del Sistema",
                    subtitulo = "Mantenedor de vehículos, destinos y tarifas vigentes de combustible",
                    icono = Icons.Default.Settings,
                    accionTexto = "Configuración",
                    onClick = { onAbrirPanel(2) }
                )
            }
        }
    }
}

/**
 * Versión mediana para pantallas intermedias o modo horizontal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenMediana(
    viewModel: TeqRutaViewModel? = null,
    onNavigateTo: (Screen) -> Unit = {},
    onAbrirPanel: (Int) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TeqRuta – Panel Mediano de Operaciones") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModuloCard(
                    titulo = "Registrar Traslado",
                    subtitulo = "Técnico en terreno",
                    icono = Icons.Default.DirectionsCar,
                    accionTexto = "Iniciar",
                    onClick = { onNavigateTo(Screen.RegistroTraslado) }
                )
                ModuloCard(
                    titulo = "Jefe de Servicio",
                    subtitulo = "Control de desviaciones",
                    icono = Icons.Default.AssignmentLate,
                    accionTexto = "Revisar",
                    onClick = { onAbrirPanel(0) }
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModuloCard(
                    titulo = "Finanzas y Costos",
                    subtitulo = "Rentabilidad por cliente",
                    icono = Icons.Default.MonetizationOn,
                    accionTexto = "Analizar",
                    onClick = { onAbrirPanel(1) }
                )
                ModuloCard(
                    titulo = "Mi Perfil / Offline",
                    subtitulo = "Cámara y conectividad",
                    icono = Icons.Default.Person,
                    accionTexto = "Abrir",
                    onClick = { onNavigateTo(Screen.Profile) }
                )
            }
        }
    }
}

/**
 * Versión expandida para tablets y pantallas de escritorio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenExpandida(
    viewModel: TeqRutaViewModel? = null,
    onNavigateTo: (Screen) -> Unit = {},
    onAbrirPanel: (Int) -> Unit = {}
) {
    Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.width(90.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            NavigationRailItem(
                selected = true,
                onClick = {},
                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                label = { Text("Inicio") }
            )
            NavigationRailItem(
                selected = false,
                onClick = { onNavigateTo(Screen.RegistroTraslado) },
                icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                label = { Text("Traslado") }
            )
            NavigationRailItem(
                selected = false,
                onClick = { onAbrirPanel(0) },
                icon = { Icon(Icons.Default.AssignmentLate, contentDescription = null) },
                label = { Text("Jefatura") }
            )
            NavigationRailItem(
                selected = false,
                onClick = { onAbrirPanel(1) },
                icon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
                label = { Text("Finanzas") }
            )
            NavigationRailItem(
                selected = false,
                onClick = { onNavigateTo(Screen.Profile) },
                icon = { Icon(Icons.Default.Person, contentDescription = null) },
                label = { Text("Perfil") }
            )
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("TEQMED SpA - Sistema Centralizado TeqRuta (Tablet/Expandido)") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ModuloCard(
                        titulo = "Registro de Traslados en Terreno",
                        subtitulo = "Iniciar o finalizar visita técnica a centros asistenciales de Biobío, Ñuble y Araucanía",
                        icono = Icons.Default.DirectionsCar,
                        accionTexto = "Nuevo Traslado",
                        onClick = { onNavigateTo(Screen.RegistroTraslado) }
                    )
                    ModuloCard(
                        titulo = "Validación de Traslados (Jefe de Servicio)",
                        subtitulo = "Auditar kilometraje declarado vs distancia oficial",
                        icono = Icons.Default.AssignmentLate,
                        accionTexto = "Auditar",
                        onClick = { onAbrirPanel(0) }
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ModuloCard(
                        titulo = "Gerencia y Finanzas",
                        subtitulo = "Control de gastos y rentabilidad de contratos de mantenimiento",
                        icono = Icons.Default.MonetizationOn,
                        accionTexto = "Ver Reportes",
                        onClick = { onAbrirPanel(1) }
                    )
                    ModuloCard(
                        titulo = "Administración y Mantenedores",
                        subtitulo = "Tarifa pública CNE, flota de vehículos y clínicas catastradas",
                        icono = Icons.Default.Settings,
                        accionTexto = "Mantenedores",
                        onClick = { onAbrirPanel(2) }
                    )
                }
            }
        }
    }
}

@Composable
fun ModuloCard(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    accionTexto: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(text = subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(onClick = onClick) {
                Text(accionTexto)
            }
        }
    }
}

// =========================================================================
// Previews de adaptabilidad exigidos por la Guía 9 de Duoc UC
// =========================================================================

@Preview(name = "Compacto - Teléfono Móvil", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
fun PreviewHomeScreenCompacta() {
    TeqRutaTheme {
        HomeScreenCompacta()
    }
}

@Preview(name = "Mediano - Plegable", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
fun PreviewHomeScreenMediana() {
    TeqRutaTheme {
        HomeScreenMediana()
    }
}

@Preview(name = "Expandido - Tablet", widthDp = 840, heightDp = 1000, showBackground = true)
@Composable
fun PreviewHomeScreenExpandida() {
    TeqRutaTheme {
        HomeScreenExpandida()
    }
}
