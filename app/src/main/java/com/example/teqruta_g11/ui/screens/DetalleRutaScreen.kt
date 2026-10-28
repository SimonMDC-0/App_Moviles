package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.teqruta_g11.ui.theme.AlertaDesviacion
import com.example.teqruta_g11.ui.theme.NormalEnRango
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import java.util.Locale

/**
 * Pantalla de detalle de ruta Screen.Detail(itemId) construida con buildRoute().
 * Permite al Administrador inspeccionar la ficha completa del traslado con foto de evidencia,
 * cálculo desglosado de costos y botones de acción (Aprobar / Observar).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleRutaScreen(
    itemId: String,
    viewModel: TeqRutaViewModel,
    onNavigateBack: () -> Unit
) {
    val traslados by viewModel.traslados.collectAsState()
    val traslado = traslados.find { it.id == itemId } ?: viewModel.buscarTrasladoPorId(itemId)
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ficha de Traslado: $itemId") },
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
        if (traslado == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No se encontró el traslado con ID: $itemId", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            val destino = traslado.destino
            val tieneDesviacion = traslado.desviacionKm > 0
            val esAprobado = traslado.estadoValidacion == "APROBADO" || traslado.validadoPorJefe

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Estado de Revisión
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when (traslado.estadoValidacion) {
                            "APROBADO" -> NormalEnRango.copy(alpha = 0.15f)
                            "OBSERVADO" -> AlertaDesviacion.copy(alpha = 0.15f)
                            else -> Color(0xFFFFF3E0)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estado de Validación Jefatura",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = when (traslado.estadoValidacion) {
                                    "APROBADO" -> "VALIDADO Y APROBADO [✓]"
                                    "OBSERVADO" -> "OBSERVADO / RECHAZADO [✗]"
                                    else -> "PENDIENTE DE REVISIÓN"
                                },
                                fontWeight = FontWeight.Bold,
                                color = when (traslado.estadoValidacion) {
                                    "APROBADO" -> NormalEnRango
                                    "OBSERVADO" -> AlertaDesviacion
                                    else -> Color(0xFFE65100)
                                }
                            )
                        }

                        Icon(
                            imageVector = when (traslado.estadoValidacion) {
                                "APROBADO" -> Icons.Default.CheckCircle
                                "OBSERVADO" -> Icons.Default.Cancel
                                else -> Icons.Default.Warning
                            },
                            contentDescription = null,
                            tint = when (traslado.estadoValidacion) {
                                "APROBADO" -> NormalEnRango
                                "OBSERVADO" -> AlertaDesviacion
                                else -> Color(0xFFE65100)
                            }
                        )
                    }
                }

                // Evidencia Fotográfica Capturada
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Evidencia Fotográfica en Terreno",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        if (traslado.evidenciaUri != null) {
                            AsyncImage(
                                model = traslado.evidenciaUri,
                                contentDescription = "Evidencia de traslado",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Sin fotografía adjunta (Odómetro registrado manualmente)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Datos de la Visita y Destino
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Datos de la Visita Médica", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Clínica / Destino: ${destino.nombre} (${destino.ciudad})", fontWeight = FontWeight.SemiBold)
                        Text("Dirección: ${destino.ubicacion}")
                        Text("Técnico Responsable: ${traslado.tecnicoNombre}")
                        Text("Vehículo / Patente: ${traslado.vehiculoPatente}")
                        Text("Horario Registrado: ${traslado.horaInicio} - ${traslado.horaFin} hrs")
                        if (!traslado.coordenadasGps.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Auditoría GPS: ${traslado.coordenadasGps}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Comparativa de Distancias y Desviación
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Control de Kilometraje y Desviación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Distancia Oficial Catastrada:")
                            Text("${destino.distanciaOficialKm} km", fontWeight = FontWeight.Bold)
                        }
                        if (traslado.odometroInicial != null && traslado.odometroFinal != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Lectura Odómetros (Salida ➜ Llegada):")
                                Text("${traslado.odometroInicial} km ➜ ${traslado.odometroFinal} km", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Kilometraje Declarado:")
                            Text("${traslado.kmDeclarado} km", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Desviación Registrada:")
                            val signo = if (traslado.desviacionKm > 0) "+${String.format(Locale.US, "%.1f", traslado.desviacionKm)}" else String.format(Locale.US, "%.1f", traslado.desviacionKm)
                            Text(
                                "$signo km",
                                fontWeight = FontWeight.Bold,
                                color = if (tieneDesviacion) AlertaDesviacion else NormalEnRango
                            )
                        }
                    }
                }

                // Desglose Financiero
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Desglose Financiero Auditable", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tarifa Combustible Aplicada:")
                            Text("$${traslado.tarifaCombustibleLitro.toInt()} CLP / Litro")
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Peajes Oficiales del Tramo:")
                            Text("$${destino.costoPeaje.toInt()} CLP")
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("COSTO TOTAL LIQUIDADO:", fontWeight = FontWeight.Bold)
                            Text(
                                "$${traslado.costoTotalCalculado.toInt()} CLP",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Botones de Acción para el Administrador
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.validarTraslado(traslado.id, aprobado = false)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertaDesviacion)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Observar")
                    }

                    Button(
                        onClick = {
                            viewModel.validarTraslado(traslado.id, aprobado = true)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NormalEnRango)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aprobar")
                    }
                }
            }
        }
    }
}
