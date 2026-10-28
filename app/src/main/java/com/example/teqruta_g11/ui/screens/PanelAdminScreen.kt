package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.teqruta_g11.model.DestinoClinica
import com.example.teqruta_g11.model.RegistroTraslado
import com.example.teqruta_g11.model.Vehiculo
import com.example.teqruta_g11.ui.theme.AlertaDesviacion
import com.example.teqruta_g11.ui.theme.NormalEnRango
import com.example.teqruta_g11.ui.theme.TeqRutaTheme
import com.example.teqruta_g11.ui.utils.obtenerWindowSizeClass
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * PANEL DEL ADMINISTRADOR (TEQMED SpA).
 * Concentra el control operativo, de jefatura y finanzas de la empresa:
 * - Navegación estructurada con ModalNavigationDrawer y TopAppBar.
 * - Adaptabilidad responsiva para Compact, Medium y Expanded con obtenerWindowSizeClass().
 * - Módulo 1: Validación de Rutas y Control de Desviaciones (Jefatura).
 * - Módulo 2: Auditoría de Costos y Rentabilidad por Cliente, Técnico y Vehículo (Finanzas).
 * - Módulo 3: Mantenedor Centralizado de Camionetas, Destinos y Tarifas CNE (Administración).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAdminScreen(
    viewModel: TeqRutaViewModel,
    onCerrarSesion: () -> Unit,
    onNavigateToDetalle: (String) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var moduloActivo by remember { mutableIntStateOf(0) } // 0: Jefatura, 1: Finanzas, 2: Mantenedor

    val empleado by viewModel.empleadoActual.collectAsState()
    val windowSizeClass = obtenerWindowSizeClass()
    val widthSizeClass = windowSizeClass.widthSizeClass

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(310.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                // Encabezado del Menú Lateral
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "TEQMED SpA – Control Central",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = empleado?.presentarse() ?: "Administrador del Sistema y Finanzas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Cargo: ${empleado?.mostrarPuesto() ?: "Jefe de Servicio"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Módulos Obligatorios del Menú
                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null) },
                    label = { Text("Validación y Desviaciones") },
                    selected = moduloActivo == 0,
                    onClick = {
                        moduloActivo = 0
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
                    label = { Text("Auditoría de Costos y Finanzas") },
                    selected = moduloActivo == 1,
                    onClick = {
                        moduloActivo = 1
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Mantenedores del Sistema") },
                    selected = moduloActivo == 2,
                    onClick = {
                        moduloActivo = 2
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    label = { Text("Cerrar Sesión", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onCerrarSesion()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = when (moduloActivo) {
                                    0 -> "Jefatura: Validación de Rutas"
                                    1 -> "Finanzas: Auditoría de Rentabilidad"
                                    else -> "Administración: Mantenedores"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "TEQMED SpA • ${empleado?.nombre ?: "Administrador"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir Menú Lateral")
                        }
                    },
                    actions = {
                        IconButton(onClick = onCerrarSesion) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Cerrar Sesión"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Adaptabilidad según WindowWidthSizeClass (Compact, Medium, Expanded)
                when (moduloActivo) {
                    0 -> Modulo1ValidacionRutas(
                        viewModel = viewModel,
                        widthSizeClass = widthSizeClass,
                        onNavigateToDetalle = onNavigateToDetalle
                    )
                    1 -> Modulo2AuditoriaFinanzas(
                        viewModel = viewModel,
                        widthSizeClass = widthSizeClass
                    )
                    2 -> Modulo3MantenedorAdmin(
                        viewModel = viewModel,
                        widthSizeClass = widthSizeClass
                    )
                }
            }
        }
    }
}

// =========================================================================
// MÓDULO 1: Validación de Rutas y Control de Desviaciones (Jefatura)
// =========================================================================

@Composable
fun Modulo1ValidacionRutas(
    viewModel: TeqRutaViewModel,
    widthSizeClass: WindowWidthSizeClass,
    onNavigateToDetalle: (String) -> Unit
) {
    val traslados by viewModel.traslados.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (widthSizeClass == WindowWidthSizeClass.Expanded) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Panel de Control y Validación de Traslados (Jefatura)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Compare la distancia oficial del tramo contra el kilometraje declarado por el trabajador. Si detecta desvíos, puede aprobar u observar en tiempo real.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        items(traslados) { traslado ->
            TarjetaAdminTraslado(
                traslado = traslado,
                onAprobar = { viewModel.validarTraslado(traslado.id, aprobado = true) },
                onObservar = { viewModel.validarTraslado(traslado.id, aprobado = false) },
                onClickFicha = { onNavigateToDetalle(traslado.id) }
            )
        }
    }
}

@Composable
fun TarjetaAdminTraslado(
    traslado: RegistroTraslado,
    onAprobar: () -> Unit,
    onObservar: () -> Unit,
    onClickFicha: () -> Unit
) {
    val distanciaOficial = traslado.destino.distanciaOficialKm
    val tieneDesviacion = traslado.desviacionKm > 0
    val esAprobado = traslado.estadoValidacion == "APROBADO" || traslado.validadoPorJefe

    var mostrarDialogoDecision by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickFicha() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Cabecera: ID y Estado de Validación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = traslado.id,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = if (esAprobado) NormalEnRango.copy(alpha = 0.15f) else Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (esAprobado) "APROBADO [✓]" else if (traslado.estadoValidacion == "OBSERVADO") "OBSERVADO [X]" else "PENDIENTE",
                        color = if (esAprobado) NormalEnRango else if (traslado.estadoValidacion == "OBSERVADO") MaterialTheme.colorScheme.error else Color(0xFFE65100),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "${traslado.destino.nombre} (${traslado.destino.ciudad})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Técnico: ${traslado.tecnicoNombre} • Camioneta: ${traslado.vehiculoPatente}",
                style = MaterialTheme.typography.bodySmall
            )

            // Comparativa Visual: Distancia Oficial vs Kilometraje Declarado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Distancia Oficial", style = MaterialTheme.typography.labelSmall)
                    Text("${distanciaOficial} km", fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Declarado por Técnico", style = MaterialTheme.typography.labelSmall)
                    Text("${traslado.kmDeclarado} km", fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Costo Calculado", style = MaterialTheme.typography.labelSmall)
                    Text("$${traslado.costoTotalCalculado.toInt()} CLP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Alerta visual de desviación positiva detectada (desviacionKm > 0)
            if (tieneDesviacion) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AlertaDesviacion.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AlertaDesviacion,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ALERTA DE DESVIACIÓN DETECTADA: +${String.format(Locale.US, "%.1f", traslado.desviacionKm)} km sobre la ruta oficial.",
                            color = AlertaDesviacion,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Botones de acción en tiempo real: Ver Ficha y Aprobar/Rechazar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onClickFicha,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ver Ficha",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = { mostrarDialogoDecision = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (esAprobado) NormalEnRango else MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (esAprobado) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.FactCheck,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Aprobar / Rechazar",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Ventana modal para escoger opción de Aprobar o Rechazar
    if (mostrarDialogoDecision) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoDecision = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.FactCheck,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Validación de Traslado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Resumen de la ruta
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = traslado.id,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Estado: ${traslado.estadoValidacion}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (esAprobado) NormalEnRango else if (traslado.estadoValidacion == "OBSERVADO") MaterialTheme.colorScheme.error else Color(0xFFE65100)
                                )
                            }
                            Text(
                                text = "${traslado.destino.nombre} (${traslado.destino.ciudad})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Técnico: ${traslado.tecnicoNombre} • Camioneta: ${traslado.vehiculoPatente}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Oficial: ${distanciaOficial} km", style = MaterialTheme.typography.bodySmall)
                                Text("Declarado: ${traslado.kmDeclarado} km", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Costo calculado: $${traslado.costoTotalCalculado.toInt()} CLP",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Alerta si tiene desviación
                    if (tieneDesviacion) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AlertaDesviacion.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = AlertaDesviacion,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Alerta: +${String.format(Locale.US, "%.1f", traslado.desviacionKm)} km de sobrecosto/desvío.",
                                    color = AlertaDesviacion,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = "Seleccione una opción para este traslado:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Opción Aprobar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAprobar()
                                mostrarDialogoDecision = false
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = NormalEnRango.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = NormalEnRango,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Aprobar Traslado",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NormalEnRango
                                )
                                Text(
                                    text = "Validar kilometraje y autorizar pago de costos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Opción Rechazar / Observar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onObservar()
                                mostrarDialogoDecision = false
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Rechazar / Observar",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Rechazar o marcar observaciones por desvío.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoDecision = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// =========================================================================
// MÓDULO 2: Auditoría de Costos y Rentabilidad por Cliente, Técnico y Vehículo
// =========================================================================

@Composable
fun Modulo2AuditoriaFinanzas(
    viewModel: TeqRutaViewModel,
    widthSizeClass: WindowWidthSizeClass
) {
    val traslados by viewModel.traslados.collectAsState()
    val destinos by viewModel.destinos.collectAsState()
    val vehiculos by viewModel.vehiculos.collectAsState()

    var filtroCliente by remember { mutableStateOf("Todos") }
    var filtroTecnico by remember { mutableStateOf("Todos") }
    var filtroVehiculo by remember { mutableStateOf("Todos") }

    // Filtrado con funciones de orden superior (filter)
    val trasladosFiltrados = remember(filtroCliente, filtroTecnico, filtroVehiculo, traslados) {
        traslados.filter { t ->
            val coincideCliente = filtroCliente == "Todos" || t.destino.nombre.contains(filtroCliente, ignoreCase = true)
            val coincideTecnico = filtroTecnico == "Todos" || t.tecnicoNombre.contains(filtroTecnico, ignoreCase = true)
            val coincideVehiculo = filtroVehiculo == "Todos" || t.vehiculoPatente.equals(filtroVehiculo, ignoreCase = true)
            coincideCliente && coincideTecnico && coincideVehiculo
        }
    }

    // Operación de colecciones: Map<String, Any>, ciclo for y (valor as? Double) ?: 0.0
    val metricasAuditoria: Map<String, Any> = remember(trasladosFiltrados) {
        var acumuladorTotal = 0.0
        for (traslado in trasladosFiltrados) {
            val costoSeguro: Double = (traslado.costoTotalCalculado as? Double) ?: 0.0
            acumuladorTotal += costoSeguro
        }
        val promedio = if (trasladosFiltrados.isNotEmpty()) acumuladorTotal / trasladosFiltrados.size else 0.0
        val totalKmRecorridos = trasladosFiltrados.map { it.kmDeclarado }.sum()

        mapOf(
            "totalGasto" to acumuladorTotal,
            "costoPromedio" to promedio,
            "totalKm" to totalKmRecorridos,
            "cantidadViajes" to trasladosFiltrados.size
        )
    }

    val totalGasto = (metricasAuditoria["totalGasto"] as? Double) ?: 0.0
    val costoPromedio = (metricasAuditoria["costoPromedio"] as? Double) ?: 0.0
    val totalKm = (metricasAuditoria["totalKm"] as? Double) ?: 0.0
    val cantidadViajes = (metricasAuditoria["cantidadViajes"] as? Int) ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Auditoría de Costos y Rentabilidad (Finanzas)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Filtre por Centro Médico (Cliente), Técnico o Vehículo para evaluar el costo acumulado y la rentabilidad de cada contrato de servicio.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Filtros reactivos por Cliente, Técnico y Vehículo
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Criterios de Auditoría", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)

                    // Filtro por Cliente
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cliente: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        val clientesDisponibles = listOf("Todos") + destinos.map { it.nombre }
                        var expCliente by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { expCliente = true }) {
                                Text(filtroCliente.take(24), style = MaterialTheme.typography.bodySmall)
                            }
                            DropdownMenu(expanded = expCliente, onDismissRequest = { expCliente = false }) {
                                clientesDisponibles.forEach { c ->
                                    DropdownMenuItem(
                                        text = { Text(c) },
                                        onClick = {
                                            filtroCliente = c
                                            expCliente = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Filtro por Vehículo
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vehículo: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(6.dp))
                        val vehiculosDisponibles = listOf("Todos") + vehiculos.map { it.patente }
                        var expVehiculo by remember { mutableStateOf(false) }
                        Box {
                            OutlinedButton(onClick = { expVehiculo = true }) {
                                Text(filtroVehiculo, style = MaterialTheme.typography.bodySmall)
                            }
                            DropdownMenu(expanded = expVehiculo, onDismissRequest = { expVehiculo = false }) {
                                vehiculosDisponibles.forEach { v ->
                                    DropdownMenuItem(
                                        text = { Text(v) },
                                        onClick = {
                                            filtroVehiculo = v
                                            expVehiculo = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tarjetas de Métricas de Rentabilidad (Auditoría con Map<String, Any>)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Gasto Acumulado", style = MaterialTheme.typography.labelSmall)
                        Text(
                            "$${totalGasto.toInt()} CLP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Promedio por Viaje", style = MaterialTheme.typography.labelSmall)
                        Text(
                            "$${costoPromedio.toInt()} CLP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Km", style = MaterialTheme.typography.labelSmall)
                        Text(
                            "${String.format(Locale.US, "%.0f", totalKm)} km",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Detalle de Rutas Auditadas ($cantidadViajes traslados)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(trasladosFiltrados) { t ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.destino.nombre, fontWeight = FontWeight.Bold)
                        Text("Técnico: ${t.tecnicoNombre} • Patente: ${t.vehiculoPatente}", style = MaterialTheme.typography.bodySmall)
                        Text("${t.kmDeclarado} km • Peajes: $${t.destino.costoPeaje.toInt()} CLP", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "$${t.costoTotalCalculado.toInt()} CLP",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// =========================================================================
// MÓDULO 3: Mantenedor Centralizado de Camionetas, Destinos y Tarifas CNE
// =========================================================================

@Composable
fun Modulo3MantenedorAdmin(
    viewModel: TeqRutaViewModel,
    widthSizeClass: WindowWidthSizeClass
) {
    val tarifa95Actual by viewModel.tarifa95.collectAsState()
    val tarifaDieselActual by viewModel.tarifaDiesel.collectAsState()
    val vehiculos by viewModel.vehiculos.collectAsState()
    val destinos by viewModel.destinos.collectAsState()

    var tarifa95Texto by remember(tarifa95Actual) { mutableStateOf(tarifa95Actual.toInt().toString()) }
    var tarifaDieselTexto by remember(tarifaDieselActual) { mutableStateOf(tarifaDieselActual.toInt().toString()) }

    // Diálogos para Agregar Camioneta y Destino
    var mostrarDialogoVehiculo by remember { mutableStateOf(false) }
    var mostrarDialogoDestino by remember { mutableStateOf(false) }

    var patNueva by remember { mutableStateOf("") }
    var modNuevo by remember { mutableStateOf("") }
    var rendNuevo by remember { mutableStateOf("12.5") }
    var esPartNuevo by remember { mutableStateOf(false) }

    var nomDestNuevo by remember { mutableStateOf("") }
    var ciuDestNuevo by remember { mutableStateOf("Concepción") }
    var dirDestNuevo by remember { mutableStateOf("") }
    var kmDestNuevo by remember { mutableStateOf("15.0") }
    var peajeDestNuevo by remember { mutableStateOf("0") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Mantenedor Centralizado de Flota, Destinos y Tarifas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Administre las tarifas oficiales de combustible por litro (CNE), gestione la flota de camionetas y centros médicos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Mantenedor de Tarifas Oficiales de Combustibles CNE (DataStore centralizado)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalGasStation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Tarifas Oficiales de Combustibles CNE",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Persistidas en DataStore y aplicadas según tipo de vehículo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Fila comparativa de los 2 combustibles vigentes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tarjeta 95 Octanos
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "⛽ Gasolina 95",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$${tarifa95Actual.toInt()} CLP / L",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Vehículos Particulares",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Tarjeta Diésel
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "🛢️ Petróleo Diésel",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$${tarifaDieselActual.toInt()} CLP / L",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Camionetas Empresa",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text(
                        text = "Actualizar Valores CNE ($/Litro):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    // Campos de texto para modificar ambas tarifas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = tarifa95Texto,
                            onValueChange = { tarifa95Texto = it },
                            label = { Text("95 Octanos ($/L)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = tarifaDieselTexto,
                            onValueChange = { tarifaDieselTexto = it },
                            label = { Text("Diésel ($/L)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Botón para persistir ambas tarifas en DataStore
                    Button(
                        onClick = {
                            val v95 = tarifa95Texto.toDoubleOrNull()
                            val vDiesel = tarifaDieselTexto.toDoubleOrNull()
                            if (v95 != null && v95 > 0 && vDiesel != null && vDiesel > 0) {
                                viewModel.actualizarTarifasCombustibles(v95, vDiesel)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Guardar Tarifas de Combustible")
                    }
                }
            }
        }

        // Mantenedor de Vehículos / Camionetas
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Camionetas y Vehículos Catastrados (${vehiculos.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = { mostrarDialogoVehiculo = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agregar Vehículo")
                }
            }
        }

        items(vehiculos) { v ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = v.modelo,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Patente: ${v.patente} • ${if (v.esParticular) "Vehículo Particular" else "Camioneta Corporativa Empresa"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.defaultMinSize(minWidth = 74.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", v.rendimientoKmPorLitro)} km/L",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Mantenedor de Destinos (Clínicas y Hospitales)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Centros Médicos Catastrados (${destinos.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = { mostrarDialogoDestino = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agregar Destino")
                }
            }
        }

        items(destinos) { d ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(d.nombre, fontWeight = FontWeight.Bold)
                    Text("${d.ciudad} • ${d.ubicacion}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Distancia Oficial: ${d.distanciaOficialKm} km • Peaje: $${d.costoPeaje.toInt()} CLP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Diálogo para Agregar Vehículo
    if (mostrarDialogoVehiculo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoVehiculo = false },
            title = { Text("Registrar Nueva Camioneta / Vehículo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = patNueva, onValueChange = { patNueva = it }, label = { Text("Patente (ej: LL-CC-88)") })
                    OutlinedTextField(value = modNuevo, onValueChange = { modNuevo = it }, label = { Text("Modelo (ej: Toyota Hilux 4x4)") })
                    OutlinedTextField(value = rendNuevo, onValueChange = { rendNuevo = it }, label = { Text("Rendimiento (km/L)") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = esPartNuevo, onCheckedChange = { esPartNuevo = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("¿Es vehículo particular del técnico?")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rend = rendNuevo.toDoubleOrNull() ?: 12.0
                        viewModel.agregarVehiculo(patNueva, modNuevo, esPartNuevo, rend)
                        mostrarDialogoVehiculo = false
                        patNueva = ""
                        modNuevo = ""
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoVehiculo = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo para Agregar Destino
    if (mostrarDialogoDestino) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoDestino = false },
            title = { Text("Registrar Nuevo Centro Médico") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nomDestNuevo, onValueChange = { nomDestNuevo = it }, label = { Text("Nombre Clínica / Hospital") })
                    OutlinedTextField(value = ciuDestNuevo, onValueChange = { ciuDestNuevo = it }, label = { Text("Ciudad (Concepción, Chillán, etc.)") })
                    OutlinedTextField(value = dirDestNuevo, onValueChange = { dirDestNuevo = it }, label = { Text("Dirección / Ubicación") })
                    OutlinedTextField(value = kmDestNuevo, onValueChange = { kmDestNuevo = it }, label = { Text("Distancia Oficial en km") })
                    OutlinedTextField(value = peajeDestNuevo, onValueChange = { peajeDestNuevo = it }, label = { Text("Costo de Peajes (CLP)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val km = kmDestNuevo.toDoubleOrNull() ?: 20.0
                        val peaje = peajeDestNuevo.toDoubleOrNull() ?: 0.0
                        viewModel.agregarDestino(nomDestNuevo, ciuDestNuevo, dirDestNuevo, km, peaje)
                        mostrarDialogoDestino = false
                        nomDestNuevo = ""
                        dirDestNuevo = ""
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoDestino = false }) { Text("Cancelar") }
            }
        )
    }
}

// =========================================================================
// Previews de Adaptabilidad requeridos (Compact, Medium, Expanded)
// =========================================================================

@Preview(name = "Panel Admin - Compact (Teléfono Móvil)", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
fun PreviewPanelAdminCompact() {
    TeqRutaTheme {
        Surface {
            Text("Preview Panel Admin Compact (Teléfono Móvil - 1 Columna)")
        }
    }
}

@Preview(name = "Panel Admin - Medium (Plegable / Tablet Pequeña)", widthDp = 600, heightDp = 900, showBackground = true)
@Composable
fun PreviewPanelAdminMedium() {
    TeqRutaTheme {
        Surface {
            Text("Preview Panel Admin Medium (Multipanel Adaptativo)")
        }
    }
}

@Preview(name = "Panel Admin - Expanded (Tablet / Escritorio)", widthDp = 840, heightDp = 1000, showBackground = true)
@Composable
fun PreviewPanelAdminExpanded() {
    TeqRutaTheme {
        Surface {
            Text("Preview Panel Admin Expanded (Dashboard Completo Expandido)")
        }
    }
}
