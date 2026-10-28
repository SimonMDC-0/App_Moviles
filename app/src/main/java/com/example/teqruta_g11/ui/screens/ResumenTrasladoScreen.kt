package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.teqruta_g11.ui.theme.AlertaDesviacion
import com.example.teqruta_g11.ui.theme.NormalEnRango
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import java.util.Locale

/**
 * Pantalla de resumen y confirmación de traslado (Guía 11).
 * Consume el ViewModel compartido mediante collectAsState() sin necesidad de pasar
 * argumentos manuales por la ruta, mostrando el desglose financiero auditable
 * y la verificación automática de desviaciones.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumenTrasladoScreen(
    viewModel: TeqRutaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val estado by viewModel.estadoFormulario.collectAsState()
    val modoOffline by viewModel.modoOfflineActivo.collectAsState()
    val scrollState = rememberScrollState()

    val destino = viewModel.obtenerDestinoSeleccionado()
    val vehiculo = viewModel.obtenerVehiculoSeleccionado()
    val tarifaCombustible = viewModel.obtenerTarifaCombustibleActual()

    val kmDeclarado = estado.kmDeclarado.toDoubleOrNull() ?: 0.0
    val distanciaOficial = destino?.distanciaOficialKm ?: 0.0
    val desviacion = viewModel.calcularDesviacionActual()

    val rendimiento = if ((vehiculo?.rendimientoKmPorLitro ?: 0.0) > 0.0) vehiculo!!.rendimientoKmPorLitro else 12.0
    val litrosConsumidos = if (rendimiento > 0) kmDeclarado / rendimiento else 0.0
    val subtotalCombustible = litrosConsumidos * tarifaCombustible
    val peaje = destino?.costoPeaje ?: 0.0
    val costoTotal = subtotalCombustible + peaje

    val umbralPorcentaje = distanciaOficial * 0.10
    val umbralEfectivo = if (umbralPorcentaje > 5.0) umbralPorcentaje else 5.0
    val tieneDesviacion = desviacion > umbralEfectivo

    var mostrarDialogoExito by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumen y Auditoría de Traslado") },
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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta de Identificación del Traslado
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = destino?.nombre ?: "Centro Médico",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text("Ubicación: ${destino?.ubicacion ?: ""} (${destino?.ciudad ?: ""})", style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Técnico: ${estado.tecnicoNombre}", style = MaterialTheme.typography.bodyMedium)
                    Text("Vehículo: ${vehiculo?.modelo ?: ""} [${vehiculo?.patente ?: ""}] - ${if (vehiculo?.esParticular == true) "Particular" else "Empresa"}", style = MaterialTheme.typography.bodyMedium)
                    Text("Horario de Visita: ${estado.horaInicio} - ${estado.horaFin} hrs", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Tarjeta de Control y Comparación de Distancias
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Auditoría de Kilometraje y Desviación",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Distancia Oficial Catastrada:")
                        Text("${String.format(Locale.US, "%.1f", distanciaOficial)} km", fontWeight = FontWeight.Bold)
                    }

                    if (estado.odometroInicial.isNotBlank() && estado.odometroFinal.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Odómetros (Salida ➜ Llegada):")
                            Text("${estado.odometroInicial} km ➜ ${estado.odometroFinal} km", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kilometraje Declarado Odómetro:")
                        Text("${String.format(Locale.US, "%.1f", kmDeclarado)} km", fontWeight = FontWeight.Bold)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Diferencia Registrada:")
                        val signo = if (desviacion > 0) "+${String.format(Locale.US, "%.1f", desviacion)}" else String.format(Locale.US, "%.1f", desviacion)
                        Text("$signo km", fontWeight = FontWeight.Bold)
                    }

                    if (!estado.coordenadasGps.isNullOrBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ubicación GPS:")
                            }
                            Text(estado.coordenadasGps ?: "", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    // Badge de Estado de Desviación
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .background(
                                color = if (tieneDesviacion) AlertaDesviacion.copy(alpha = 0.15f) else NormalEnRango.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (tieneDesviacion) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (tieneDesviacion) AlertaDesviacion else NormalEnRango
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (tieneDesviacion) {
                                    "DESVIACIÓN DETECTADA (>10% / 5 km): Traslado sujeto a validación obligatoria del Jefe de Servicio."
                                } else {
                                    "DISTANCIA DENTRO DEL RANGO NORMAL DE TOLERANCIA."
                                },
                                color = if (tieneDesviacion) AlertaDesviacion else NormalEnRango,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Tarjeta de Desglose de Costos Auditables
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Cálculo Centralizado de Costos (Tarifa Oficial)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Consumo Estimado de Combustible:")
                        Text("${String.format(Locale.US, "%.2f", litrosConsumidos)} L (${vehiculo?.rendimientoKmPorLitro} km/L)", style = MaterialTheme.typography.bodyMedium)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val tipoComb = if (vehiculo?.esParticular == true) "Gasolina 95" else "Diésel"
                        Text("Tarifa Vigente CNE ($tipoComb):")
                        Text("$${tarifaCombustible.toInt()} CLP / L", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal Combustible:")
                        Text("$${subtotalCombustible.toInt()} CLP", style = MaterialTheme.typography.bodyMedium)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Peajes Oficiales del Tramo:")
                        Text("$${peaje.toInt()} CLP", style = MaterialTheme.typography.bodyMedium)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("COSTO TOTAL LIQUIDADO:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "$${costoTotal.toInt()} CLP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Tarjeta de Conectividad y Respaldo Offline
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (modoOffline == true) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (modoOffline == true) Icons.Default.CloudOff else Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = if (modoOffline == true) Color(0xFFE65100) else Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (modoOffline == true) {
                            "Modo Terreno Offline Activo: El traslado se guardará de forma segura en el dispositivo (garantía de hasta 8 horas sin pérdida de datos)."
                        } else {
                            "Modo En Línea: El traslado se sincronizará de inmediato con la central de TEQMED SpA."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (modoOffline == true) Color(0xFFE65100) else Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón de Confirmación Definitiva
            Button(
                onClick = {
                    viewModel.confirmarYGuardarTraslado()
                    mostrarDialogoExito = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirmar y Guardar Traslado", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (mostrarDialogoExito) {
        AlertDialog(
            onDismissRequest = {
                viewModel.limpiarFormulario()
                mostrarDialogoExito = false
                onNavigateHome()
            },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NormalEnRango) },
            title = { Text("Traslado Registrado con Éxito") },
            text = {
                Text("El traslado ha sido ingresado al sistema de TEQMED SpA con costo centralizado de $${costoTotal.toInt()} CLP. Si hubo desviación, se envió la notificación correspondiente al Jefe de Servicio.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.limpiarFormulario()
                    mostrarDialogoExito = false
                    onNavigateHome()
                }) {
                    Text("Aceptar y Volver al Inicio")
                }
            }
        )
    }
}
