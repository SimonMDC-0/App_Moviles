package com.example.teqruta_g11.model

import android.net.Uri

/**
 * Representa los posibles errores de validación de cada campo en el formulario
 * de registro de traslados en terreno (Guía 11).
 */
data class TrasladoErrores(
    val tecnicoNombre: String? = null,
    val correoTecnico: String? = null,
    val claveAutorizacion: String? = null,
    val destinoSeleccionado: String? = null,
    val vehiculoPatente: String? = null,
    val odometroInicial: String? = null,
    val odometroFinal: String? = null,
    val kmDeclarado: String? = null,
    val horaInicio: String? = null,
    val horaFin: String? = null
)

/**
 * Estado reactivo completo de la interfaz de usuario para el formulario de traslado.
 * Modela todos los campos de entrada, estados de selección, checkbox de declaración jurada,
 * URI de imagen de respaldo y el objeto contenedor de errores.
 */
data class TrasladoUiState(
    val tecnicoNombre: String = "",
    val correoTecnico: String = "",
    val claveAutorizacion: String = "",
    val destinoSeleccionado: String = "",
    val vehiculoPatente: String = "",
    val horaInicio: String = "08:00",
    val horaFin: String = "10:00",
    val odometroInicial: String = "",
    val odometroFinal: String = "",
    val kmDeclarado: String = "",
    val confirmaDatosVeridicos: Boolean = false,
    val imagenUri: Uri? = null,
    val coordenadasGps: String? = null,
    val errores: TrasladoErrores = TrasladoErrores()
)
