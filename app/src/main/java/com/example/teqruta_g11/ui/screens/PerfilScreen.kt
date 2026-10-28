package com.example.teqruta_g11.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.widget.Toast
import com.example.teqruta_g11.model.Empleado
import com.example.teqruta_g11.navigation.Screen
import com.example.teqruta_g11.ui.components.ImagenInteligente
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import java.io.File

/**
 * Función auxiliar para crear de forma segura un URI temporal mediante FileProvider
 * para capturar fotografías con la cámara del dispositivo móvil (Guía 13).
 */
fun crearUriFotoTemporal(context: Context): Uri {
    val tempFile = File.createTempFile(
        "teqruta_${System.currentTimeMillis()}_",
        ".jpg",
        context.cacheDir
    ).apply {
        createNewFile()
        deleteOnExit()
    }
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        tempFile
    )
}

/**
 * Pantalla de perfil de usuario, recursos nativos de cámara/galería (Guía 13)
 * y gestión animada de estados locales con DataStore Preferences (Guía 12).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    viewModel: TeqRutaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateTo: (Screen) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Estado reactivo de la imagen
    val imagenUri by viewModel.imagenPerfilUri.collectAsState()

    // Estado reactivo de DataStore (Modo Offline y loader)
    val estadoOffline by viewModel.modoOfflineActivo.collectAsState()
    val mostrarMensaje by viewModel.mostrarMensaje.collectAsState()

    // Variable temporal para recordar el URI generado para la cámara
    var uriCamaraTemporal by remember { mutableStateOf<Uri?>(null) }

    // Launcher para seleccionar imagen desde la galería
    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uriSeleccionada: Uri? ->
        if (uriSeleccionada != null) {
            viewModel.actualizarImagen(uriSeleccionada)
        }
    }

    // Launcher para capturar imagen con la cámara nativa mediante FileProvider
    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { capturaExitosa: Boolean ->
        if (capturaExitosa && uriCamaraTemporal != null) {
            viewModel.actualizarImagen(uriCamaraTemporal)
        }
    }

    var mostrarDialogoPermisoCamara by remember { mutableStateOf(false) }

    val launcherPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val uri = crearUriFotoTemporal(context)
                uriCamaraTemporal = uri
                launcherCamara.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error al abrir cámara: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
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
                uriCamaraTemporal = uri
                launcherCamara.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error al abrir cámara: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            launcherPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    // Instancia POO de Empleado (Guía EA1)
    val empleadoTeqmed = remember {
        Empleado(
            nombre = "Carlos Muñoz Ramos",
            edad = 34,
            rol = "Técnico Especialista en Equipamiento Médico",
            salario = 850000.0
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil y Operación en Terreno") },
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
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigateTo(Screen.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { onNavigateTo(Screen.RegistroTraslado) },
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = "Registrar") },
                    label = { Text("Registrar") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Pantalla actual */ },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") }
                )
            }
        }
    ) { paddingValues ->
        if (estadoOffline == null) {
            // Loader con CircularProgressIndicator mientras carga DataStore (Guía 12)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Cargando preferencias y conectividad...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            val estaActivo = estadoOffline!!

            // Animación de color de botón con tween de 500 ms (Guía 12)
            val colorBotonAnimado by animateColorAsState(
                targetValue = if (estaActivo) Color(0xFFE65100) else Color(0xFF2E7D32),
                animationSpec = tween(durationMillis = 500),
                label = "ColorBotonOffline"
            )

            // Estado derivado para el texto del botón (Guía 12)
            val textoBoton by remember(estaActivo) {
                derivedStateOf {
                    if (estaActivo) "Desactivar Modo Terreno (Sincronizar)" else "Activar Modo Terreno Offline (Hasta 8 Horas)"
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Componente ImagenInteligente centrado (Guía 13)
                ImagenInteligente(
                    imagenUri = imagenUri,
                    tamanio = 140.dp
                )

                // Botones de Cámara y Galería
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            abrirCamaraConPermiso()
                        }
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cámara")
                    }

                    OutlinedButton(
                        onClick = {
                            launcherGaleria.launch("image/*")
                        }
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Galería")
                    }
                }

                // Información del Perfil (POO Empleado y Persona)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = empleadoTeqmed.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = empleadoTeqmed.presentarse(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Cargo: ${empleadoTeqmed.mostrarPuesto()}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Tarifa Base Autorizada: $${empleadoTeqmed.obtenerSalario().toInt()} CLP / hora",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sección de Modo Offline y Persistencia con DataStore (Guía 12)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (estaActivo) Icons.Default.CloudOff else Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = if (estaActivo) Color(0xFFE65100) else Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Operación en Terreno Sin Conectividad",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = if (estaActivo) {
                                "MODO OFFLINE ACTIVO: Puede registrar traslados sin señal hasta por 8 horas. Los datos quedarán resguardados localmente."
                            } else {
                                "MODO EN LÍNEA: La aplicación transmite directamente a la base de datos de TEQMED SpA."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Botón animado con color interactivo y derivedStateOf
                        Button(
                            onClick = { viewModel.alternarModoOffline() },
                            colors = ButtonDefaults.buttonColors(containerColor = colorBotonAnimado),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(text = textoBoton, style = MaterialTheme.typography.titleSmall)
                        }

                        // Feedback visual animado con AnimatedVisibility
                        AnimatedVisibility(visible = mostrarMensaje) {
                            Text(
                                text = if (estaActivo) {
                                    "¡Modo offline activado y guardado en DataStore!"
                                } else {
                                    "¡Modo online activado y traslados sincronizados!"
                                },
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoPermisoCamara) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoPermisoCamara = false },
            title = { Text("Permiso de Cámara Requerido") },
            text = { Text("Para tomar fotografías con la cámara es necesario otorgar el permiso correspondiente.") },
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