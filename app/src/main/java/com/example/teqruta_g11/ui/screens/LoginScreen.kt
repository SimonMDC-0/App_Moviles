package com.example.teqruta_g11.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.teqruta_g11.model.ResultadoLogin
import com.example.teqruta_g11.navigation.Screen
import com.example.teqruta_g11.viewmodel.MainViewModel
import com.example.teqruta_g11.viewmodel.TeqRutaViewModel
import kotlinx.coroutines.launch

/**
 * Ventana de inicio de sesión obligatoria (LoginScreen) para TeqRuta (TEQMED SpA).
 * Punto de entrada único del sistema (startDestination del NavHost).
 * Implementa autenticación asíncrona no bloqueante con corrutinas y delay(2000L),
 * indicador CircularProgressIndicator, evaluación exhaustiva con when y función de ámbito let
 * para bifurcar hacia el Panel del Trabajador o el Panel del Administrador.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: TeqRutaViewModel,
    mainViewModel: MainViewModel? = null,
    onNavigateToTrabajador: (() -> Unit)? = null,
    onNavigateToAdmin: (() -> Unit)? = null
) {
    var usuario by remember { mutableStateOf("trabajador") }
    var contrasena by remember { mutableStateOf("1234") }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val estadoLogin by viewModel.estadoLogin.collectAsState()
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Reacción reactiva al cambio de estado de autenticación asíncrona
    LaunchedEffect(estadoLogin) {
        when (val res = estadoLogin) {
            is ResultadoLogin.Exito -> {
                // Función de ámbito 'let' sobre el perfil obtenido
                res.perfil.let { perfil ->
                    mensajeError = null
                    if (perfil.rol == "TRABAJADOR") {
                        if (mainViewModel != null) {
                            mainViewModel.navigateTo(
                                screen = Screen.PanelTrabajador,
                                popUpToRoute = Screen.Login,
                                inclusive = true
                            )
                        } else {
                            onNavigateToTrabajador?.invoke()
                        }
                    } else if (perfil.rol == "ADMIN") {
                        if (mainViewModel != null) {
                            mainViewModel.navigateTo(
                                screen = Screen.PanelAdmin,
                                popUpToRoute = Screen.Login,
                                inclusive = true
                            )
                        } else {
                            onNavigateToAdmin?.invoke()
                        }
                    }
                }
            }
            is ResultadoLogin.Error -> {
                mensajeError = res.mensaje
            }
            is ResultadoLogin.Autenticando -> {
                mensajeError = null
            }
            null -> {
                mensajeError = null
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TeqRuta – TEQMED SpA", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Encabezado Corporativo TEQMED SpA
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = "Control de Traslados en Terreno",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Ingrese sus credenciales corporativas para acceder al panel correspondiente según su rol asignado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Campo Usuario
                OutlinedTextField(
                    value = usuario,
                    onValueChange = {
                        usuario = it
                        mensajeError = null
                    },
                    label = { Text("Usuario / Identificador *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = estadoLogin !is ResultadoLogin.Autenticando
                )

                // Campo Contraseña con PasswordVisualTransformation
                OutlinedTextField(
                    value = contrasena,
                    onValueChange = {
                        contrasena = it
                        mensajeError = null
                    },
                    label = { Text("Contraseña de Acceso *") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = estadoLogin !is ResultadoLogin.Autenticando
                )

                // Mensaje de Error en color de error
                if (mensajeError != null) {
                    Text(
                        text = mensajeError ?: "Credenciales incorrectas",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Botón Iniciar Sesión o CircularProgressIndicator durante 2 segundos
                if (estadoLogin is ResultadoLogin.Autenticando) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Verificando credenciales con el servidor corporativo (2s)...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            scope.launch {
                                viewModel.autenticarUsuario(usuario, contrasena)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Iniciar Sesión", style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tarjeta Informativa Discreta con Credenciales de Prueba (Para Evaluación)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Credenciales de Demostración (Evaluación):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "• Técnico en Terreno: usuario 'trabajador' | clave '1234'",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• Administrador / Jefatura: usuario 'admin' | clave '1234'",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
