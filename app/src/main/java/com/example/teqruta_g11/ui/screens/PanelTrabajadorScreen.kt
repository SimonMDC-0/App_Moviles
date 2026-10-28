package com.example.teqruta_g11.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.teqruta_g11.model.Empleado
import com.example.teqruta_g11.model.RegistroTraslado
import com.example.teqruta_g11.ui.components.ImagenInteligente
import com.example.teqruta_g11.ui.theme.AlertaDesviacion
import com.example.teqruta_g11.ui.theme.NormalEnRango
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import com.google.android.gms.location.LocationServices
import java.io.File
import java.util.Locale

/**
 * Función utilitaria para formatear el ingreso de hora en formato estricto 00:00 (HH:mm).
 */
fun formatearInputHora(input: String): String {
    val digitos = input.filter { it.isDigit() }.take(4)
    return when {
        digitos.length >= 3 -> {
            val hh = digitos.substring(0, 2).toIntOrNull() ?: 0
            val validHh = if (hh > 23) "23" else digitos.substring(0, 2)
            val mmDigits = digitos.substring(2)
            val mm = mmDigits.toIntOrNull() ?: 0
            val validMm = if (mmDigits.length == 2 && mm > 59) "59" else mmDigits
            "$validHh:$validMm"
        }
        else -> digitos
    }
}

/**
 * Diálogo interactivo nativo TimePickerDialog para seleccionar la hora (formato 24h).
 */
fun mostrarSelectorHora(context: Context, horaActual: String, onHoraSeleccionada: (String) -> Unit) {
    val partes = horaActual.split(":")
    val horaInicial = partes.getOrNull(0)?.toIntOrNull() ?: 8
    val minutoInicial = partes.getOrNull(1)?.toIntOrNull() ?: 0
    TimePickerDialog(
        context,
        { _, h, m ->
            onHoraSeleccionada(String.format(Locale.US, "%02d:%02d", h, m))
        },
        horaInicial,
        minutoInicial,
        true
    ).show()
}

/**
 * PANEL DEL TRABAJADOR / TÉCNICO EN TERRENO (TEQMED SpA).
 *
 * Flujo optimizado para terreno:
 * - Ventana principal por defecto: Traslados ya realizados (Historial).
 * - Botón de Modo Offline interactivo en la parte superior del panel (TopAppBar).
 * - Formulario de registro de ruta ultra-compacto, cómodo y sin clave de confirmación.
 * - Validación estricta de odómetro final >= odómetro inicial y horarios en formato 00:00.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelTrabajadorScreen(
    viewModel: TeqRutaViewModel,
    onCerrarSesion: () -> Unit,
    onNavigateToResumen: () -> Unit
) {
    val context = LocalContext.current
    // Pestaña inicial: 0 = "Traslados Realizados" (Requerimiento de usuario)
    var pestañaActiva by remember { mutableIntStateOf(0) }
    val usuario by viewModel.usuarioAutenticado.collectAsState()
    val estadoOffline by viewModel.modoOfflineActivo.collectAsState()
    val estaOffline = estadoOffline == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TeqRuta – Técnico",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = usuario?.nombreUsuario ?: "Carlos Muñoz Ramos (Técnico)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    // Botón superior de Modo Offline
                    FilledTonalButton(
                        onClick = {
                            viewModel.alternarModoOffline()
                            Toast.makeText(
                                context,
                                if (!estaOffline) "Modo Offline activado (guardado local Room)"
                                else "Modo Online activado (sincronización activa)",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (estaOffline) Color(0xFFFFCC80) else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (estaOffline) Color(0xFFE65100) else MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .padding(end = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (estaOffline) Icons.Default.CloudOff else Icons.Default.CloudDone,
                            contentDescription = "Estado Conexión",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (estaOffline) "OFFLINE" else "ONLINE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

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
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestañaActiva == 0,
                    onClick = { pestañaActiva = 0 },
                    icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = "Traslados Realizados") },
                    label = { Text("Traslados Realizados") }
                )
                NavigationBarItem(
                    selected = pestañaActiva == 1,
                    onClick = { pestañaActiva = 1 },
                    icon = { Icon(Icons.Default.AddLocation, contentDescription = "Registrar Ruta") },
                    label = { Text("Registrar Ruta") }
                )
                NavigationBarItem(
                    selected = pestañaActiva == 2,
                    onClick = { pestañaActiva = 2 },
                    icon = { Icon(Icons.Default.CloudSync, contentDescription = "Sincronización") },
                    label = { Text("Sincronización") }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (pestañaActiva) {
                0 -> MisTrasladosTrabajadorView(
                    viewModel = viewModel,
                    onIrARegistrar = { pestañaActiva = 1 }
                )
                1 -> RegistroRutaView(
                    viewModel = viewModel,
                    onRutaRegistrada = {
                        pestañaActiva = 0
                        onNavigateToResumen()
                    },
                    onVerDetalleResumen = onNavigateToResumen
                )
                2 -> EstadoOfflineTrabajadorView(viewModel = viewModel)
            }
        }
    }
}

/**
 * Formulario compacto, cómodo y práctico de Registro de Traslado en Terreno.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroRutaView(
    viewModel: TeqRutaViewModel,
    onRutaRegistrada: () -> Unit,
    onVerDetalleResumen: () -> Unit
) {
    val context = LocalContext.current
    val estado by viewModel.estadoFormulario.collectAsState()
    val scrollState = rememberScrollState()

    var expandedDestinos by remember { mutableStateOf(false) }
    var expandedVehiculos by remember { mutableStateOf(false) }

    val destinoSeleccionado = viewModel.obtenerDestinoSeleccionado()
    val vehiculoSeleccionado = viewModel.obtenerVehiculoSeleccionado()
    val destinos by viewModel.destinos.collectAsState()
    val vehiculos by viewModel.vehiculos.collectAsState()

    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var mostrarDialogoPermisoCamara by remember { mutableStateOf(false) }

    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onImagenUriChange(uri)
        }
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && tempCameraUri != null) {
            viewModel.onImagenUriChange(tempCameraUri)
        }
    }

    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val uri = crearUriFotoTemporal(context)
                tempCameraUri = uri
                launcherCamara.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "No se pudo iniciar la cámara: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            mostrarDialogoPermisoCamara = true
        }
    }

    fun abrirCamaraConPermiso() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            try {
                val uri = crearUriFotoTemporal(context)
                tempCameraUri = uri
                launcherCamara.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "No se pudo iniciar la cámara: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            launcherPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var mensajeGps by remember { mutableStateOf<String?>(null) }
    var cargandoGps by remember { mutableStateOf(false) }

    fun capturarUbicacionGps() {
        cargandoGps = true
        mensajeGps = null
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                cargandoGps = false
                if (loc != null) {
                    val latStr = String.format(Locale.US, "%.5f", loc.latitude)
                    val lonStr = String.format(Locale.US, "%.5f", loc.longitude)
                    viewModel.onCoordenadasGpsChange("$latStr, $lonStr")
                    Toast.makeText(context, "GPS fijado: $latStr, $lonStr", Toast.LENGTH_SHORT).show()
                } else {
                    val mockGps = "-36.82699, -73.04977"
                    viewModel.onCoordenadasGpsChange(mockGps)
                    Toast.makeText(context, "GPS registrado: $mockGps", Toast.LENGTH_SHORT).show()
                }
            }.addOnFailureListener {
                cargandoGps = false
                val mockGps = "-36.82699, -73.04977"
                viewModel.onCoordenadasGpsChange(mockGps)
            }
        } catch (e: SecurityException) {
            cargandoGps = false
            mensajeGps = "Permiso de ubicación no disponible"
        }
    }

    val launcherPermisoGps = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            capturarUbicacionGps()
        } else {
            mensajeGps = "Permiso GPS no concedido."
        }
    }

    fun solicitarGps() {
        val fineCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fineCheck == PackageManager.PERMISSION_GRANTED || coarseCheck == PackageManager.PERMISSION_GRANTED) {
            capturarUbicacionGps()
        } else {
            launcherPermisoGps.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Registrar Nuevo Traslado",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // 1. Selector de Destino
        ExposedDropdownMenuBox(
            expanded = expandedDestinos,
            onExpandedChange = { expandedDestinos = !expandedDestinos },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = destinoSeleccionado?.let { "${it.nombre} (${it.ciudad})" } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Destino (Clínica / Hospital) *") },
                placeholder = { Text("Seleccione Centro Médico") },
                leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDestinos) },
                isError = estado.errores.destinoSeleccionado != null,
                supportingText = {
                    estado.errores.destinoSeleccionado?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    } ?: destinoSeleccionado?.let {
                        Text("${it.distanciaOficialKm} km oficial | Peaje: $${it.costoPeaje.toInt()} CLP")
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
                                    "${dest.ciudad} • ${dest.distanciaOficialKm} km",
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

        // 2. Selector de Camioneta / Vehículo Asignado
        ExposedDropdownMenuBox(
            expanded = expandedVehiculos,
            onExpandedChange = { expandedVehiculos = !expandedVehiculos },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = vehiculoSeleccionado?.let { "${it.modelo} [${it.patente}]" } ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Vehículo Asignado *") },
                placeholder = { Text("Seleccione Vehículo") },
                leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVehiculos) },
                isError = estado.errores.vehiculoPatente != null,
                supportingText = {
                    estado.errores.vehiculoPatente?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    } ?: vehiculoSeleccionado?.let {
                        Text("Rendimiento: ${it.rendimientoKmPorLitro} km/L • ${if (it.esParticular) "Particular" else "Empresa"}")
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
                                Text("${veh.modelo} [${veh.patente}]", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${if (veh.esParticular) "Particular" else "Empresa"} • ${veh.rendimientoKmPorLitro} km/L",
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

        // 3. Horarios en Formato 00:00 (Fila compacta)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = estado.horaInicio,
                onValueChange = { viewModel.onHoraInicioChange(formatearInputHora(it)) },
                label = { Text("Hora Inicio (00:00) *") },
                placeholder = { Text("08:00") },
                leadingIcon = {
                    IconButton(onClick = {
                        mostrarSelectorHora(context, estado.horaInicio) { viewModel.onHoraInicioChange(it) }
                    }) {
                        Icon(Icons.Default.Schedule, contentDescription = "Seleccionar Hora", modifier = Modifier.size(20.dp))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = estado.errores.horaInicio != null,
                supportingText = estado.errores.horaInicio?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = estado.horaFin,
                onValueChange = { viewModel.onHoraFinChange(formatearInputHora(it)) },
                label = { Text("Hora Término (00:00) *") },
                placeholder = { Text("10:00") },
                leadingIcon = {
                    IconButton(onClick = {
                        mostrarSelectorHora(context, estado.horaFin) { viewModel.onHoraFinChange(it) }
                    }) {
                        Icon(Icons.Default.Schedule, contentDescription = "Seleccionar Hora", modifier = Modifier.size(20.dp))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = estado.errores.horaFin != null,
                supportingText = estado.errores.horaFin?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        // 4. Odómetros: Inicial y Final con Regla de Validación (Fila compacta)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = estado.odometroInicial,
                onValueChange = { viewModel.onOdometroInicialChange(it) },
                label = { Text("Odómetro Ini (km) *") },
                placeholder = { Text("ej: 105200") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = estado.errores.odometroInicial != null,
                supportingText = estado.errores.odometroInicial?.let {
                    { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = estado.odometroFinal,
                onValueChange = { viewModel.onOdometroFinalChange(it) },
                label = { Text("Odómetro Fin (km) *") },
                placeholder = { Text("ej: 105310") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = estado.errores.odometroFinal != null,
                supportingText = estado.errores.odometroFinal?.let {
                    { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        // 5. Kilometraje Declarado del Odómetro
        OutlinedTextField(
            value = estado.kmDeclarado,
            onValueChange = { viewModel.onKmDeclaradoChange(it) },
            label = { Text("Kilometraje Declarado del Tramo (km) *") },
            placeholder = { Text("Calculado del odómetro o manual") },
            leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = estado.errores.kmDeclarado != null,
            supportingText = {
                estado.errores.kmDeclarado?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                } ?: destinoSeleccionado?.let {
                    Text("Distancia oficial: ${it.distanciaOficialKm} km")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // 6. Evidencia Fotográfica y GPS unificados (Card compacta)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ImagenInteligente(
                        imagenUri = estado.imagenUri,
                        tamanio = 54.dp
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Evidencia Fotográfica",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            OutlinedButton(
                                onClick = { abrirCamaraConPermiso() },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cámara", style = MaterialTheme.typography.labelSmall)
                            }

                            OutlinedButton(
                                onClick = { launcherGaleria.launch("image/*") },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Galería", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (estado.coordenadasGps != null) Icons.Default.CheckCircle else Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = if (estado.coordenadasGps != null) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = estado.coordenadasGps ?: "GPS: Pendiente",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (estado.coordenadasGps != null) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    OutlinedButton(
                        onClick = { solicitarGps() },
                        enabled = !cargandoGps,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        if (cargandoGps) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (estado.coordenadasGps == null) "Capturar GPS" else "Actualizar", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (mensajeGps != null && estado.coordenadasGps == null) {
                    Text(
                        text = mensajeGps ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // 7. Checkbox de Declaración de Datos Reales
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.onConfirmaDatosChange(!estado.confirmaDatosVeridicos) }
        ) {
            Checkbox(
                checked = estado.confirmaDatosVeridicos,
                onCheckedChange = { viewModel.onConfirmaDatosChange(it) }
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Declaro datos fidedignos de odómetro y ruta.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        // 8. Botón "Registrar Traslado"
        Button(
            onClick = {
                if (viewModel.validarFormulario()) {
                    val guardado = viewModel.confirmarYGuardarTraslado()
                    if (guardado != null) {
                        Toast.makeText(context, "Traslado registrado exitosamente", Toast.LENGTH_SHORT).show()
                        onRutaRegistrada()
                    }
                } else {
                    Toast.makeText(context, "Corrija los campos indicados", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Registrar Traslado", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        TextButton(
            onClick = onVerDetalleResumen,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Ver comprobante y desglose financiero previo")
        }
    }

    if (mostrarDialogoPermisoCamara) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoPermisoCamara = false },
            title = { Text("Permiso de Cámara Requerido") },
            text = { Text("Para capturar la evidencia del odómetro y visitas a centros médicos es necesario conceder permiso de cámara.") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoPermisoCamara = false
                        launcherPermisoCamara.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Solicitar Permiso")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoPermisoCamara = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/**
 * Tab: "Mis Traslados y Resumen" (Ventana principal del trabajador)
 */
@Composable
fun MisTrasladosTrabajadorView(
    viewModel: TeqRutaViewModel,
    onIrARegistrar: (() -> Unit)? = null
) {
    val traslados by viewModel.traslados.collectAsState()
    val ultimoTraslado by viewModel.ultimoTrasladoRegistrado.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tarjeta de acción rápida superior
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Traslados Realizados",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${traslados.size} traslado(s) en historial",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (onIrARegistrar != null) {
                        Button(
                            onClick = onIrARegistrar,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nueva Ruta", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Comprobante del Último Traslado Registrado
        if (ultimoTraslado != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Último Traslado Registrado",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text("Destino: ${ultimoTraslado!!.destino.nombre} (${ultimoTraslado!!.destino.ciudad})", fontWeight = FontWeight.Bold)
                        Text("Horario: ${ultimoTraslado!!.horaInicio} - ${ultimoTraslado!!.horaFin} hrs | Km: ${ultimoTraslado!!.kmDeclarado} km")
                        Text("Costo Calculado: $${ultimoTraslado!!.costoTotalCalculado.toInt()} CLP", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (ultimoTraslado!!.desviacionKm > 0) {
                                "⚠️ Desviación: +${String.format(Locale.US, "%.1f", ultimoTraslado!!.desviacionKm)} km"
                            } else {
                                "✅ En rango oficial catastrado"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (traslados.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("No hay traslados registrados aún", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Comienza registrando una nueva ruta para auditar kilometraje y combustible.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (onIrARegistrar != null) {
                            Button(onClick = onIrARegistrar) {
                                Text("Registrar Traslado")
                            }
                        }
                    }
                }
            }
        } else {
            items(traslados) { traslado ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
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

                            val esAprobado = traslado.estadoValidacion == "APROBADO" || traslado.validadoPorJefe
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (esAprobado) NormalEnRango.copy(alpha = 0.15f) else Color(0xFFFFF3E0),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (esAprobado) "Validada [✓]" else "Pendiente de validación",
                                    color = if (esAprobado) NormalEnRango else Color(0xFFE65100),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(traslado.destino.nombre, fontWeight = FontWeight.Bold)
                        Text("Horario: ${traslado.horaInicio} - ${traslado.horaFin} hrs | Vehículo: ${traslado.vehiculoPatente}", style = MaterialTheme.typography.bodySmall)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Odómetro: ${traslado.kmDeclarado} km", style = MaterialTheme.typography.bodySmall)
                            Text("$${traslado.costoTotalCalculado.toInt()} CLP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }

                        if (!traslado.coordenadasGps.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("GPS: ${traslado.coordenadasGps}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tab: "Modo Offline 8h / Perfil"
 * Control persistente con EstadoDataStore para contingencia de hasta 8 horas sin conectividad.
 */
@Composable
fun EstadoOfflineTrabajadorView(viewModel: TeqRutaViewModel) {
    val estadoOffline by viewModel.modoOfflineActivo.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()
    val empleado by viewModel.empleadoActual.collectAsState()
    val imagenUri by viewModel.imagenPerfilUri.collectAsState()
    val scrollState = rememberScrollState()

    if (estadoOffline == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Cargando preferencias y estado de red...", style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        val estaActivo = estadoOffline!!

        val colorBotonAnimado by animateColorAsState(
            targetValue = if (estaActivo) Color(0xFFE65100) else Color(0xFF2E7D32),
            animationSpec = tween(durationMillis = 500),
            label = "ColorBotonOffline"
        )

        val textoEstado by remember(estaActivo) {
            derivedStateOf {
                if (estaActivo) {
                    "Operación en contingencia activa (Hasta 8 horas sin conectividad). Registros guardados localmente."
                } else {
                    "Conexión con base de datos activa. Rutas sincronizadas en tiempo real."
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ImagenInteligente(
                        imagenUri = imagenUri,
                        tamanio = 80.dp
                    )

                    Text(
                        text = empleado?.nombre ?: "Carlos Muñoz Ramos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = empleado?.rol ?: "Técnico Especialista en Equipamiento Médico",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (estaActivo) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (estaActivo) Icons.Default.CloudOff else Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = if (estaActivo) Color(0xFFE65100) else Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (estaActivo) "Modo Offline Activo" else "Modo Online Activo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (estaActivo) Color(0xFFE65100) else Color(0xFF2E7D32)
                        )
                    }

                    Text(
                        text = textoEstado,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Button(
                        onClick = { viewModel.alternarModoOffline() },
                        colors = ButtonDefaults.buttonColors(containerColor = colorBotonAnimado),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (estaActivo) "Desactivar Modo Offline" else "Activar Modo Offline (8h)")
                    }
                }
            }

            AnimatedVisibility(visible = mostrarMensaje) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        text = if (estaActivo) "¡Modo offline activado en Room y DataStore!" else "¡Modo online y sincronización reactivada!",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
