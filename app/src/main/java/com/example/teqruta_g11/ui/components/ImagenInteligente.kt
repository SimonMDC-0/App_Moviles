package com.example.teqruta_g11.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Componente reutilizable ImagenInteligente según la Guía 13 de Duoc UC.
 * Muestra la imagen capturada con la cámara o seleccionada desde la galería
 * recortada en forma circular (CircleShape). Si el Uri es nulo, despliega
 * un ícono de perfil por defecto con estilo coherente en Material 3.
 *
 * @param imagenUri Uri de la fotografía o recurso gráfico
 * @param modifier Modificador de diseño Compose
 * @param tamanio Diámetro en dp del componente circular
 */
@Composable
fun ImagenInteligente(
    imagenUri: Uri?,
    modifier: Modifier = Modifier,
    tamanio: Dp = 130.dp
) {
    Box(
        modifier = modifier
            .size(tamanio)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 3.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (imagenUri != null) {
            AsyncImage(
                model = imagenUri,
                contentDescription = "Fotografía de técnico o evidencia en terreno",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Ícono de perfil por defecto",
                modifier = Modifier.fillMaxSize(fraction = 0.85f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
