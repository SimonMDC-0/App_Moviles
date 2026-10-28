package com.example.teqruta_g11.model

/**
 * Jerarquía de personal para TEQMED SpA aplicando los principios de la Programación
 * Orientada a Objetos (POO): Herencia, Encapsulamiento y Polimorfismo.
 */
open class Persona(
    val nombre: String,
    val edad: Int
) {
    /**
     * Método base abierto para ser sobrescrito polimórficamente por las subclases.
     */
    open fun presentarse(): String {
        return "Hola, soy $nombre y tengo $edad años."
    }
}

/**
 * Subclase Empleado que hereda de Persona y modela los perfiles de TEQMED SpA:
 * Técnico en Terreno (Trabajador) y Administrador / Jefe de Servicio.
 *
 * @param salario Atributo privado encapsulado que resguarda la información salarial o tarifa base.
 */
class Empleado(
    nombre: String,
    edad: Int,
    val rol: String,
    private val salario: Double
) : Persona(nombre, edad) {

    /**
     * Sobrescritura polimórfica de la presentación del empleado.
     */
    override fun presentarse(): String {
        return "Soy $nombre, me desempeño como $rol en TEQMED SpA."
    }

    /**
     * Expone el puesto y cargo del empleado dentro del flujo operativo de la empresa.
     */
    fun mostrarPuesto(): String {
        return rol
    }

    /**
     * Acceso controlado y encapsulado al salario/tarifa base corporativa.
     */
    fun obtenerSalario(): Double {
        return salario
    }
}
