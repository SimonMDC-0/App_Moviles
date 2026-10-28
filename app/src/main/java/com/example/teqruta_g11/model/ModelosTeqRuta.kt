package com.example.teqruta_g11.model

/**
 * Representa un vehículo de la flota de TEQMED SpA o un vehículo particular
 * utilizado por los técnicos en sus visitas a terreno.
 *
 * @param patente Identificador de placa patente única (ej: JJ-BB-12)
 * @param modelo Marca y modelo del vehículo (ej: Camioneta Nissan Navara 4x4)
 * @param esParticular Indica si es propiedad del técnico (true) o de la empresa (false)
 * @param rendimientoKmPorLitro Rendimiento mixto homologado en km/L
 */
data class Vehiculo(
    val patente: String,
    val modelo: String,
    val esParticular: Boolean,
    val rendimientoKmPorLitro: Double
)

/**
 * Representa un centro médico, hospital o clínica atendida por TEQMED SpA
 * en la Región del Biobío y macrozona sur (Concepción, Chillán, Los Ángeles, Temuco).
 *
 * @param id Identificador único del destino (ej: CLIN-001)
 * @param nombre Nombre del centro hospitalario o clínica
 * @param ciudad Ciudad donde se ubica el centro de salud
 * @param ubicacion Dirección física de la instalación médica
 * @param distanciaOficialKm Distancia oficial medida en ruta desde la sede central en Concepción
 * @param costoPeaje Tarifa oficial acumulada de peajes de ida
 */
data class DestinoClinica(
    val id: String,
    val nombre: String,
    val ciudad: String,
    val ubicacion: String,
    val distanciaOficialKm: Double,
    val costoPeaje: Double
)

/**
 * Representa el registro inmutable y auditable de un traslado técnico en terreno.
 *
 * @param id Código único del traslado (ej: TR-2026-001)
 * @param tecnicoNombre Nombre completo del técnico que realizó el viaje
 * @param vehiculoPatente Placa patente del vehículo asignado
 * @param destino Objeto DestinoClinica con los datos del centro de salud atendido
 * @param horaInicio Horario de inicio del traslado (formato HH:mm)
 * @param horaFin Horario de término del traslado (formato HH:mm)
 * @param kmDeclarado Kilometraje reportado por el técnico al finalizar
 * @param tarifaCombustibleLitro Tarifa oficial por litro de combustible aplicada en la liquidación
 * @param costoTotalCalculado Monto total en CLP calculado con la fórmula auditable
 * @param desviacionKm Diferencia entre kmDeclarado y distanciaOficialKm
 * @param estadoValidacion Estado de revisión: "PENDIENTE", "APROBADO", "OBSERVADO"
 * @param validadoPorJefe Indica si la jefatura de servicio aprobó el traslado
 * @param sincronizado Indica si el registro está sincronizado o en almacenamiento offline
 * @param evidenciaUri URI opcional de la fotografía capturada con la cámara o seleccionada desde galería
 */
data class RegistroTraslado(
    val id: String,
    val tecnicoNombre: String,
    val vehiculoPatente: String,
    val destino: DestinoClinica,
    val horaInicio: String,
    val horaFin: String,
    val kmDeclarado: Double,
    val tarifaCombustibleLitro: Double,
    val costoTotalCalculado: Double,
    val desviacionKm: Double,
    val estadoValidacion: String = "PENDIENTE",
    val validadoPorJefe: Boolean = false,
    val sincronizado: Boolean = false,
    val evidenciaUri: String? = null,
    val odometroInicial: Double? = null,
    val odometroFinal: Double? = null,
    val coordenadasGps: String? = null
)
