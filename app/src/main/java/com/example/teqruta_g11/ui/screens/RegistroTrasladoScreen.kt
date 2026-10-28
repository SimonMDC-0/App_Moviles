package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel

/**
 * Pantalla de registro reactivo de traslados en terreno (Guía 11).
 * Implementa validación de formularios, visualización de errores contextuales,
 * selectores de clínicas/hospitales y vehículos asignados, y confirmación jurada.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroTrasladoScreen(
    viewModel: TeqRutaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToResumen: () -> Unit
) {
    val estado by viewModel.estadoFormulario.collectAsState()
    val scrollState = rememberScrollState()

    var expandedDestinos by remember { mutableStateOf(false) }
    var expandedVehiculos by remember { mutableStateOf(false) }

    val destinoSeleccionado = viewModel.obtenerDestinoSeleccionado()
    val vehiculoSeleccionado = viewModel.obtenerVehiculoSeleccionado()
    val destinos by viewModel.destinos.collectAsState()
    val vehiculos by viewModel.vehiculos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Traslado en Terreno") },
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
            Text(
                text = "Datos de la Visita Médica",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Complete la información del traslado realizado para liquidación y auditoría.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Campo: Nombre del Técnico
            OutlinedTextField(
                value = estado.tecnicoNombre,
                onValueChange = { viewModel.onTecnicoNombreChange(it) },
                label = { Text("Nombre del Técnico *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = estado.errores.tecnicoNombre != null,
                supportingText = {
                    estado.errores.tecnicoNombre?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Campo: Correo Electrónico Corporativo
            OutlinedTextField(
                value = estado.correoTecnico,
                onValueChange = { viewModel.onCorreoTecnicoChange(it) },
                label = { Text("Correo Electrónico Corporativo *") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = estado.errores.correoTecnico != null,
                supportingText = {
                    estado.errores.correoTecnico?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Campo: Clave de Autorización en Terreno
            OutlinedTextField(
                value = estado.claveAutorizacion,
                onValueChange = { viewModel.onClaveAutorizacionChange(it) },
                label = { Text("Clave de Autorización (mínimo 6 caracteres) *") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = estado.errores.claveAutorizacion != null,
                supportingText = {
                    estado.errores.claveAutorizacion?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Selector: Clínica / Hospital de Destino
            ExposedDropdownMenuBox(
                expanded = expandedDestinos,
                onExpandedChange = { expandedDestinos = !expandedDestinos },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = destinoSeleccionado?.let { "${it.nombre} (${it.ciudad})" } ?: "Seleccione Destino",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Clínica / Hospital de Destino *") },
                    leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDestinos) },
                    isError = estado.errores.destinoSeleccionado != null,
                    supportingText = {
                        estado.errores.destinoSeleccionado?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        } ?: destinoSeleccionado?.let {
                            Text("Distancia oficial: ${it.distanciaOficialKm} km | Peaje: $${it.costoPeaje.toInt()} CLP")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expandedDestinos,
                    onDismissRequest = { expandedDestinos = false }
                ) {
                    destinos.forEach { dest ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(dest.nombre, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${dest.ciudad} - ${dest.distanciaOficialKm} km (Peaje $${dest.costoPeaje.toInt()})",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            },
                            onClick = {
                                viewModel.onDestinoChange(dest.id)
                                expandedDestinos = false
                            }
                        )
                    }
                }
            }

            // Selector: Vehículo Asignado
            ExposedDropdownMenuBox(
                expanded = expandedVehiculos,
                onExpandedChange = { expandedVehiculos = !expandedVehiculos },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = vehiculoSeleccionado?.let {
                        "${it.modelo} [${it.patente}] - ${if (it.esParticular) "Particular" else "Empresa"}"
                    } ?: "Seleccione Vehículo",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Vehículo Asignado *") },
                    leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVehiculos) },
                    supportingText = {
                        vehiculoSeleccionado?.let {
                            Text("Rendimiento: ${it.rendimientoKmPorLitro} km/L | ${if (it.esParticular) "Vehículo Particular del Técnico" else "Vehículo Corporativo TEQMED"}")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expandedVehiculos,
                    onDismissRequest = { expandedVehiculos = false }
                ) {
                    vehiculos.forEach { veh ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("${veh.modelo} (${veh.patente})", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "Rendimiento: ${veh.rendimientoKmPorLitro} km/L - ${if (veh.esParticular) "Particular" else "Empresa"}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            },
                            onClick = {
                                viewModel.onVehiculoChange(veh.patente)
                                expandedVehiculos = false
                            }
                        )
                    }
                }
            }

            // Fila de Horarios: Inicio y Término
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = estado.horaInicio,
                    onValueChange = { viewModel.onHoraInicioChange(it) },
                    label = { Text("Hora Inicio (HH:mm)") },
                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = estado.horaFin,
                    onValueChange = { viewModel.onHoraFinChange(it) },
                    label = { Text("Hora Fin (HH:mm)") },
                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            // Campo: Kilometraje Declarado
            OutlinedTextField(
                value = estado.kmDeclarado,
                onValueChange = { viewModel.onKmDeclaradoChange(it) },
                label = { Text("Kilometraje Declarado Odómetro (km) *") },
                leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = estado.errores.kmDeclarado != null,
                supportingText = {
                    estado.errores.kmDeclarado?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Checkbox: Confirmación y Declaración Jurada
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.onConfirmaDatosChange(!estado.confirmaDatosVeridicos) }
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = estado.confirmaDatosVeridicos,
                    onCheckedChange = { viewModel.onConfirmaDatosChange(it) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Declaro que los datos ingresados son verídicos y corresponden a la visita técnica efectuada.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón de Validación y Generación de Resumen
            Button(
                onClick = {
                    if (viewModel.validarFormulario()) {
                        onNavigateToResumen()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Calcular Costo y Generar Resumen", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
