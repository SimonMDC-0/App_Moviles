package com.example.teqruta_g11.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Delegado de preferencias locales con Jetpack DataStore según Guía 12 de Duoc UC.
 */
val Context.dataStore by preferencesDataStore(name = "preferencias_usuario")

/**
 * Gestor de persistencia local para el estado de modo offline/sincronización en terreno
 * y la tarifa de combustible auditable.
 */
class EstadoDataStore(private val context: Context) {

    companion object {
        val ESTADO_ACTIVADO = booleanPreferencesKey(name = "modo_activado")
        val TARIFA_COMBUSTIBLE = doublePreferencesKey(name = "tarifa_combustible")
        val TARIFA_95 = doublePreferencesKey(name = "tarifa_95")
        val TARIFA_DIESEL = doublePreferencesKey(name = "tarifa_diesel")
    }

    /**
     * Guarda el estado del modo offline / sincronización en DataStore.
     */
    suspend fun guardarEstado(valor: Boolean) {
        context.dataStore.edit { preferencias ->
            preferencias[ESTADO_ACTIVADO] = valor
        }
    }

    /**
     * Obtiene un flujo reactivo del estado del modo offline / sincronización.
     */
    fun obtenerEstado(): Flow<Boolean?> {
        return context.dataStore.data.map { preferencias ->
            preferencias[ESTADO_ACTIVADO]
        }
    }

    /**
     * Guarda las tarifas vigentes de Gasolina 95 y Petróleo Diésel en DataStore.
     */
    suspend fun guardarTarifasCombustibles(tarifa95: Double, tarifaDiesel: Double) {
        context.dataStore.edit { preferencias ->
            preferencias[TARIFA_95] = tarifa95
            preferencias[TARIFA_DIESEL] = tarifaDiesel
            preferencias[TARIFA_COMBUSTIBLE] = tarifaDiesel
        }
    }

    /**
     * Guarda la tarifa vigente de combustible por litro en DataStore (retrocompatibilidad).
     */
    suspend fun guardarTarifaCombustible(tarifa: Double) {
        context.dataStore.edit { preferencias ->
            preferencias[TARIFA_COMBUSTIBLE] = tarifa
            preferencias[TARIFA_DIESEL] = tarifa
        }
    }

    /**
     * Obtiene un flujo reactivo de la tarifa vigente de Gasolina 95.
     */
    fun obtenerTarifa95(): Flow<Double?> {
        return context.dataStore.data.map { preferencias ->
            preferencias[TARIFA_95]
        }
    }

    /**
     * Obtiene un flujo reactivo de la tarifa vigente de Petróleo Diésel.
     */
    fun obtenerTarifaDiesel(): Flow<Double?> {
        return context.dataStore.data.map { preferencias ->
            preferencias[TARIFA_DIESEL]
        }
    }

    /**
     * Obtiene un flujo reactivo de la tarifa vigente de combustible por litro.
     */
    fun obtenerTarifaCombustible(): Flow<Double?> {
        return context.dataStore.data.map { preferencias ->
            preferencias[TARIFA_COMBUSTIBLE]
        }
    }
}
