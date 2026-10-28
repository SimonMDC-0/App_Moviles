package com.example.teqruta_g11.data.room

import com.example.teqruta_g11.model.DestinoClinica
import com.example.teqruta_g11.model.RegistroTraslado

/**
 * Funciones de extensión para mapear bidireccionalmente entre el modelo de dominio
 * inmutable (RegistroTraslado) y la entidad relacional de Room (TrasladoEntity).
 */
fun TrasladoEntity.aModeloDominio(): RegistroTraslado {
    return RegistroTraslado(
        id = this.id,
        tecnicoNombre = this.tecnicoNombre ?: "",
        vehiculoPatente = this.vehiculoPatente ?: "",
        destino = DestinoClinica(
            id = this.destinoId ?: "CLIN-000",
            nombre = this.destinoNombre ?: "Centro Médico",
            ciudad = this.destinoCiudad ?: "Concepción",
            ubicacion = this.destinoUbicacion ?: "",
            distanciaOficialKm = this.destinoDistanciaOficialKm,
            costoPeaje = this.destinoCostoPeaje
        ),
        horaInicio = this.horaInicio ?: "08:30",
        horaFin = this.horaFin ?: "10:00",
        kmDeclarado = this.kmDeclarado,
        tarifaCombustibleLitro = this.tarifaCombustibleLitro,
        costoTotalCalculado = this.costoTotalCalculado,
        desviacionKm = this.desviacionKm,
        estadoValidacion = this.estadoValidacion ?: "PENDIENTE",
        validadoPorJefe = this.validadoPorJefe,
        sincronizado = this.sincronizado,
        evidenciaUri = this.evidenciaUri,
        odometroInicial = this.odometroInicial,
        odometroFinal = this.odometroFinal,
        coordenadasGps = this.coordenadasGps
    )
}

fun RegistroTraslado.aEntidadRoom(): TrasladoEntity {
    return TrasladoEntity(
        this.id,
        this.tecnicoNombre,
        this.vehiculoPatente,
        this.destino.id,
        this.destino.nombre,
        this.destino.ciudad,
        this.destino.ubicacion,
        this.destino.distanciaOficialKm,
        this.destino.costoPeaje,
        this.horaInicio,
        this.horaFin,
        this.kmDeclarado,
        this.tarifaCombustibleLitro,
        this.costoTotalCalculado,
        this.desviacionKm,
        this.estadoValidacion,
        this.validadoPorJefe,
        this.sincronizado,
        this.evidenciaUri,
        this.odometroInicial,
        this.odometroFinal,
        this.coordenadasGps
    )
}

