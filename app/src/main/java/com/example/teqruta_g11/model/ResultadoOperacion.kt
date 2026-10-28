package com.example.teqruta_g11.model

/**
 * Representa los datos del perfil de usuario autenticado en la plataforma TeqRuta.
 *
 * @param nombreUsuario Nombre para mostrar del usuario
 * @param email Correo electrónico corporativo
 * @param rol Rol en el sistema: "ADMIN" o "TRABAJADOR"
 */
data class PerfilUsuario(
    val nombreUsuario: String,
    val email: String,
    val rol: String
)

/**
 * Modela mediante una sealed class los tres estados exactos de la operación
 * de autenticación asíncrona en TeqRuta.
 */
sealed class ResultadoLogin {
    data class Exito(val perfil: PerfilUsuario) : ResultadoLogin()
    data class Error(val mensaje: String) : ResultadoLogin()
    data object Autenticando : ResultadoLogin()
}
