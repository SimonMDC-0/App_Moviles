package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.teqruta_g11.model.RegistroTraslado
import com.example.teqruta_g11.ui.theme.AlertaDesviacion
import com.example.teqruta_g11.ui.theme.NormalEnRango
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import java.util.Locale

/**
 * Pantalla que integra los paneles de gestión para los perfiles de
 * Jefe de Servicio Técnico, Gerencia/Finanzas y Administrador del Sistema.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelControlScreen(
    viewModel: TeqRutaViewModel,
    pestañaInicial: Int = 0,
    onNavigateBack: () -> Unit
) {
    var pestañaSeleccionada by remember { mutableIntStateOf(pestañaInicial) }
    val titulosPestañas = listOf("Jefatura de Servicio", "Finanzas y Costos", "Mantenedor Admin")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel de Gestión y Control") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = pestañaSeleccionada,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                titulosPestañas.forEachIndexed { indice, titulo ->
                    Tab(
                        selected = pestañaSeleccionada == indice,
                        onClick = { pestañaSeleccionada = indice },
                        text = { Text(titulo, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            when (pestañaSeleccionada) {
                0 -> VistaJefeServicio(viewModel)
                1 -> VistaFinanzas(viewModel)
                2 -> VistaMantenedorAdmin(viewModel)
            }
        }
    }
}

/**
 * Vista de Jefe de Servicio Técnico:
 * Revisa traslados de los técnicos, detecta discrepancias de kilometraje y aprueba registros.
 */
@Composable
fun VistaJefeServicio(viewModel: TeqRutaViewModel) {
    val traslados by viewModel.traslados.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Control de Traslados y Desviaciones",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Revise el kilometraje declarado contra la distancia oficial catastrada. Valide los traslados correctos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(traslados) { traslado ->
            TarjetaTrasladoJefatura(
                traslado = traslado,
                onAprobar = { viewModel.validarTraslado(traslado.id, aprobado = true) }
            )
        }
    }
}

@Composable
fun TarjetaTrasladoJefatura(
    traslado: RegistroTraslado,
    onAprobar: () -> Unit
) {
    val distanciaOficial = traslado.destino.distanciaOficialKm
    val umbral = if (distanciaOficial * 0.10 > 5.0) distanciaOficial * 0.10 else 5.0
    val tieneDesviacion = traslado.desviacionKm > umbral

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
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
                if (traslado.validadoPorJefe) {
                    Text(
                        text = "APROBADO",
                        color = NormalEnRango,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "PENDIENTE",
                        color = Color(0xFFF57C00),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "${traslado.destino.nombre} (${traslado.destino.ciudad})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text("Técnico: ${traslado.tecnicoNombre} | Vehículo: ${traslado.vehiculoPatente}")
            Text("Horario: ${traslado.horaInicio} - ${traslado.horaFin} hrs")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Distancia Oficial: ${distanciaOficial} km")
                Text("Declarado: ${traslado.kmDeclarado} km", fontWeight = FontWeight.Bold)
            }

            // Badge de desviación
            val signo = if (traslado.desviacionKm > 0) "+${String.format(Locale.US, "%.1f", traslado.desviacionKm)}" else String.format(Locale.US, "%.1f", traslado.desviacionKm)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (tieneDesviacion) AlertaDesviacion.copy(alpha = 0.12f) else NormalEnRango.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (tieneDesviacion) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (tieneDesviacion) AlertaDesviacion else NormalEnRango,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (tieneDesviacion) {
                            "Diferencia: $signo km ⚠️ Supera tolerancia permitida (>10%)"
                        } else {
                            "Diferencia: $signo km ✅ En rango normal"
                        },
                        color = if (tieneDesviacion) AlertaDesviacion else NormalEnRango,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Costo: $${traslado.costoTotalCalculado.toInt()} CLP",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (!traslado.validadoPorJefe) {
                    Button(
                        onClick = onAprobar,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Aprobar")
                    }
                }
            }
        }
    }
}

/**
 * Vista de Gerencia y Finanzas:
 * Consulta el costo real de traslados agrupado por cliente/clínica, técnico y vehículo.
 */
@Composable
fun VistaFinanzas(viewModel: TeqRutaViewModel) {
    val traslados by viewModel.traslados.collectAsState()
    var filtroCliente by remember { mutableStateOf("Todos") }

    val trasladosFiltrados = remember(filtroCliente, traslados) {
        if (filtroCliente == "Todos") traslados else traslados.filter { it.destino.nombre.contains(filtroCliente, ignoreCase = true) }
    }

    val gastoTotal = viewModel.obtenerGastoTotal(trasladosFiltrados)
    val costoPromedio = viewModel.obtenerCostoPromedio(trasladosFiltrados)
    val totalKm = trasladosFiltrados.sumOf { it.kmDeclarado }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Consolidado Financiero de Movilización",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Análisis de rentabilidad de contratos de mantenimiento médico por cliente y vehículo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Filtro por Cliente
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Filtrar por Centro de Salud / Cliente:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Todos", "Chillán", "Concepción", "Los Ángeles").forEach { cliente ->
                            FilterChip(
                                selected = filtroCliente == cliente,
                                onClick = { filtroCliente = cliente },
                                label = { Text(cliente) }
                            )
                        }
                    }
                }
            }
        }

        // Tarjetas de Métricas Ejecutivas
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
                        Text("Gasto Total", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "$${gastoTotal.toInt()} CLP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Costo Promedio", style = MaterialTheme.typography.labelMedium)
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
                        Text("Km Totales", style = MaterialTheme.typography.labelMedium)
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

        // Listado de Registros para Auditoría
        item {
            Text(
                text = "Detalle de Traslados Liquidados (${trasladosFiltrados.size})",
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
                        Text("Técnico: ${t.tecnicoNombre} | Patente: ${t.vehiculoPatente}", style = MaterialTheme.typography.bodySmall)
                        Text("${t.kmDeclarado} km | Peaje: $${t.destino.costoPeaje.toInt()} CLP", style = MaterialTheme.typography.bodySmall)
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

/**
 * Vista de Administrador del Sistema:
 * Catastro de vehículos, clínicas/hospitales y mantenedor de tarifa de combustible.
 */
@Composable
fun VistaMantenedorAdmin(viewModel: TeqRutaViewModel) {
    val tarifaActual by viewModel.tarifaCombustible.collectAsState()
    val vehiculos by viewModel.vehiculos.collectAsState()
    val destinos by viewModel.destinos.collectAsState()
    var nuevaTarifaTexto by remember { mutableStateOf(tarifaActual.toInt().toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Mantenedores del Sistema TEQMED SpA",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Gestione los vehículos de flota, destinos regionales y tarifa oficial por litro de combustible.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Mantenedor de Tarifa de Combustible (DataStore)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tarifa Oficial Combustible (CNE / Bencina en Línea)", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "Tarifa vigente persistida en el dispositivo: $${tarifaActual.toInt()} CLP / Litro",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = nuevaTarifaTexto,
                            onValueChange = { nuevaTarifaTexto = it },
                            label = { Text("Nueva Tarifa ($/L)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val valor = nuevaTarifaTexto.toDoubleOrNull()
                                if (valor != null && valor > 0) {
                                    viewModel.actualizarTarifaCombustible(valor)
                                }
                            }
                        ) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }

        // Flota de Vehículos
        item {
            Text(
                text = "Flota de Vehículos Registrados (${vehiculos.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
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
                        Text(v.modelo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Patente: ${v.patente} | ${if (v.esParticular) "Vehículo Particular" else "Corporativo Empresa"}",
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

        // Catastro de Destinos Regionales
        item {
            Text(
                text = "Catastro Regional de Clínicas y Hospitales (${destinos.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(destinos) { d ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(d.nombre, fontWeight = FontWeight.Bold)
                    Text("${d.ciudad} - ${d.ubicacion}", style = MaterialTheme.typography.bodySmall)
                    Text("Distancia Oficial: ${d.distanciaOficialKm} km | Peaje: $${d.costoPeaje.toInt()} CLP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
