package com.example.teqruta_g11.ui.utils

import android.app.Activity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Utilidad reutilizable para calcular y clasificar el tamaño de pantalla del dispositivo
 * en Compact, Medium o Expanded según la Guía 9 de Duoc UC.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun obtenerWindowSizeClass(): WindowSizeClass {
    val context = LocalContext.current
    val activity = context as Activity
    return calculateWindowSizeClass(activity = activity)
}
