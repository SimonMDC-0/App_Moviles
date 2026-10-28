package com.example.teqruta_g11.data

import android.content.Context
import com.example.teqruta_g11.data.room.TeqRutaDatabase
import com.example.teqruta_g11.data.room.TrasladoDao
import com.example.teqruta_g11.data.room.aEntidadRoom
import com.example.teqruta_g11.data.room.aModeloDominio
import com.example.teqruta_g11.model.DestinoClinica
import com.example.teqruta_g11.model.PerfilUsuario
import com.example.teqruta_g11.model.RegistroTraslado
import com.example.teqruta_g11.model.ResultadoLogin
import com.example.teqruta_g11.model.Vehiculo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Repositorio central de datos para el proyecto TeqRuta (TEQMED SpA).
 * Gestiona catastro inmutable y mutable de vehículos, destinos, fuentes públicas de combustible,
 * persistencia relacional local en SQLite mediante Room Database (@Entity, @Dao, @Database),
 * y cálculo de costos mediante POO y programación funcional.
 */
class RepositorioTeqRuta private constructor(context: Context? = null) {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var database: TeqRutaDatabase? = null
    private var trasladoDao: TrasladoDao? = null

    companion object {
        @Volatile
        private var INSTANCE: RepositorioTeqRuta? = null

        fun getInstance(context: Context? = null): RepositorioTeqRuta {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: RepositorioTeqRuta(context?.applicationContext).also { INSTANCE = it }
            }
        }
    }

    init {
        context?.let { ctx ->
            inicializarRoom(ctx)
        }
    }

    /**
     * Inicializa la base de datos Room (teqruta_database) y sincroniza los registros
     * iniciales de prueba en SQLite.
     */
    fun inicializarRoom(context: Context) {
        if (database == null) {
            database = TeqRutaDatabase.obtenerBaseDatos(context)
            trasladoDao = database?.trasladoDao()

            repositoryScope.launch {
                try {
                    val guardados = trasladoDao?.obtenerTodos()
                    if (guardados.isNullOrEmpty()) {
                        // Pre-poblar Room con la lista inicial de demostración
                        val iniciales = _traslados.value.map { it.aEntidadRoom() }
                        trasladoDao?.insertarTodos(iniciales)
                    } else {
                        // Cargar desde SQLite Room a la memoria reactiva de la aplicación
                        val mapeados = guardados.map { it.aModeloDominio() }
                        _traslados.value = mapeados
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // Catastro de vehículos de la empresa y particulares
    private val _vehiculos = MutableStateFlow<List<Vehiculo>>(
        listOf(
            Vehiculo(
                patente = "JJ-BB-12",
                modelo = "Camioneta Nissan Navara 4x4",
                esParticular = false,
                rendimientoKmPorLitro = 12.5
            ),
            Vehiculo(
                patente = "PF-KL-45",
                modelo = "Furgón Peugeot Partner Diésel",
                esParticular = false,
                rendimientoKmPorLitro = 14.0
            ),
            Vehiculo(
                patente = "HR-ST-89",
                modelo = "Camioneta Toyota Hilux 4x4",
                esParticular = false,
                rendimientoKmPorLitro = 11.8
            ),
            Vehiculo(
                patente = "CF-ZX-34",
                modelo = "Automóvil Chevrolet Sail 1.5",
                esParticular = true,
                rendimientoKmPorLitro = 15.0
            ),
            Vehiculo(
                patente = "KY-RR-77",
                modelo = "Automóvil Hyundai Accent 1.4",
                esParticular = true,
                rendimientoKmPorLitro = 15.5
            )
        )
    )
    val vehiculos: StateFlow<List<Vehiculo>> = _vehiculos.asStateFlow()

    // Catastro de destinos de clínicas y hospitales atendidos desde Concepción
    private val _destinos = MutableStateFlow<List<DestinoClinica>>(
        listOf(
            DestinoClinica(
                id = "CLIN-001",
                nombre = "Clínica Biobío",
                ciudad = "Talcahuano / San Pedro",
                ubicacion = "Av. Jorge Alessandri 3515",
                distanciaOficialKm = 12.0,
                costoPeaje = 0.0
            ),
            DestinoClinica(
                id = "CLIN-002",
                nombre = "Hospital Regional de Concepción",
                ciudad = "Concepción Centro",
                ubicacion = "San Martín 1436",
                distanciaOficialKm = 8.5,
                costoPeaje = 0.0
            ),
            DestinoClinica(
                id = "CLIN-003",
                nombre = "Clínica Andes Salud Chillán",
                ciudad = "Chillán",
                ubicacion = "Panamericana Norte km 401",
                distanciaOficialKm = 105.0,
                costoPeaje = 2400.0
            ),
            DestinoClinica(
                id = "CLIN-004",
                nombre = "Hospital Clínico Herminda Martín",
                ciudad = "Chillán",
                ubicacion = "Francisco Ramírez 10",
                distanciaOficialKm = 108.0,
                costoPeaje = 2400.0
            ),
            DestinoClinica(
                id = "CLIN-005",
                nombre = "Complejo Asistencial Dr. Víctor Ríos Ruiz",
                ciudad = "Los Ángeles",
                ubicacion = "Av. Ricardo Vicuña 147",
                distanciaOficialKm = 130.0,
                costoPeaje = 3100.0
            ),
            DestinoClinica(
                id = "CLIN-006",
                nombre = "Clínica Alemana de Temuco",
                ciudad = "Temuco",
                ubicacion = "Senador Estébanez 645",
                distanciaOficialKm = 295.0,
                costoPeaje = 6200.0
            ),
            DestinoClinica(
                id = "CLIN-007",
                nombre = "Hospital Dr. Hernán Henríquez Aravena",
                ciudad = "Temuco",
                ubicacion = "Manuel Montt 115",
                distanciaOficialKm = 298.0,
                costoPeaje = 6200.0
            ),
            DestinoClinica(
                id = "CLIN-008",
                nombre = "Centro Diálisis Lota / Hospital Coronel",
                ciudad = "Coronel",
                ubicacion = "Av. Lautaro 300",
                distanciaOficialKm = 32.0,
                costoPeaje = 1100.0
            )
        )
    )
    val destinos: StateFlow<List<DestinoClinica>> = _destinos.asStateFlow()

    // Configuración pública (CNE / fuente pública de precios de combustible)
    val configuracionPublica: Map<String, Any> = mapOf(
        "fuente" to "Comisión Nacional de Energía (CNE) - Bencina en Línea",
        "tarifaCombustiblePorLitro" to 1280.0,
        "region" to "Región del Biobío",
        "umbralDesviacionPorcentaje" to 0.10,
        "umbralDesviacionKmFijo" to 5.0
    )

    // Estado reactivo de traslados registrados
    private val _traslados = MutableStateFlow<List<RegistroTraslado>>(inicializarTraslados())
    val traslados: StateFlow<List<RegistroTraslado>> = _traslados.asStateFlow()

    private fun inicializarTraslados(): List<RegistroTraslado> {
        val listaDest = _destinos.value
        val destChillan = listaDest[2]
        val destHospConce = listaDest[1]
        val destLosAngeles = listaDest[4]
        val destTemuco = listaDest[5]

        return listOf(
            RegistroTraslado(
                id = "TR-2026-001",
                tecnicoNombre = "Carlos Muñoz Ramos",
                vehiculoPatente = "JJ-BB-12",
                destino = destChillan,
                horaInicio = "08:15",
                horaFin = "10:30",
                kmDeclarado = 119.0, // Desviación de +14 km
                tarifaCombustibleLitro = 1280.0,
                costoTotalCalculado = ((119.0 / 12.5) * 1280.0) + destChillan.costoPeaje,
                desviacionKm = 14.0,
                estadoValidacion = "PENDIENTE",
                validadoPorJefe = false,
                sincronizado = true,
                evidenciaUri = null
            ),
            RegistroTraslado(
                id = "TR-2026-002",
                tecnicoNombre = "Carlos Muñoz Ramos",
                vehiculoPatente = "PF-KL-45",
                destino = destHospConce,
                horaInicio = "11:00",
                horaFin = "11:45",
                kmDeclarado = 9.0,
                tarifaCombustibleLitro = 1280.0,
                costoTotalCalculado = ((9.0 / 14.0) * 1280.0) + destHospConce.costoPeaje,
                desviacionKm = 0.5,
                estadoValidacion = "APROBADO",
                validadoPorJefe = true,
                sincronizado = true,
                evidenciaUri = null
            ),
            RegistroTraslado(
                id = "TR-2026-003",
                tecnicoNombre = "Carlos Muñoz Ramos",
                vehiculoPatente = "CF-ZX-34",
                destino = destLosAngeles,
                horaInicio = "07:30",
                horaFin = "10:15",
                kmDeclarado = 145.0, // Desviación de +15 km
                tarifaCombustibleLitro = 1280.0,
                costoTotalCalculado = ((145.0 / 15.0) * 1280.0) + destLosAngeles.costoPeaje,
                desviacionKm = 15.0,
                estadoValidacion = "PENDIENTE",
                validadoPorJefe = false,
                sincronizado = false, // Modo offline
                evidenciaUri = null
            ),
            RegistroTraslado(
                id = "TR-2026-004",
                tecnicoNombre = "Carlos Muñoz Ramos",
                vehiculoPatente = "JJ-BB-12",
                destino = destTemuco,
                horaInicio = "06:00",
                horaFin = "11:00",
                kmDeclarado = 296.0,
                tarifaCombustibleLitro = 1280.0,
                costoTotalCalculado = ((296.0 / 12.5) * 1280.0) + destTemuco.costoPeaje,
                desviacionKm = 1.0,
                estadoValidacion = "APROBADO",
                validadoPorJefe = true,
                sincronizado = true,
                evidenciaUri = null
            )
        )
    }

    // =========================================================================
    // Métodos con Algoritmos Iterativos (Ciclos for y conversión segura as? Double)
    // =========================================================================

    fun buscarVehiculoPorPatente(patente: String): Vehiculo? {
        for (v in _vehiculos.value) {
            if (v.patente.equals(patente.trim(), ignoreCase = true)) {
                return v
            }
        }
        return null
    }

    fun buscarDestinoPorNombreOId(termino: String): DestinoClinica? {
        for (d in _destinos.value) {
            if (d.id.equals(termino.trim(), ignoreCase = true) ||
                d.nombre.contains(termino.trim(), ignoreCase = true)
            ) {
                return d
            }
        }
        return null
    }

    fun buscarTrasladoPorId(id: String): RegistroTraslado? {
        for (t in _traslados.value) {
            if (t.id.equals(id.trim(), ignoreCase = true)) {
                return t
            }
        }
        return null
    }

    fun calcularGastoTotal(lista: List<RegistroTraslado>): Double {
        var acumulador = 0.0
        for (traslado in lista) {
            val costoSeguro: Double = (traslado.costoTotalCalculado as? Double) ?: 0.0
            acumulador += costoSeguro
        }
        return acumulador
    }

    fun calcularCostoPromedio(lista: List<RegistroTraslado>): Double {
        if (lista.isEmpty()) return 0.0
        var i = 0
        var suma = 0.0
        while (i < lista.size) {
            val costo: Double = (lista[i].costoTotalCalculado as? Double) ?: 0.0
            suma += costo
            i++
        }
        return suma / lista.size
    }

    // =========================================================================
    // Métodos con Programación Funcional (filter y map)
    // =========================================================================

    fun obtenerTrasladosConDesviacion(): List<RegistroTraslado> {
        return _traslados.value.filter { traslado ->
            traslado.desviacionKm > 0
        }
    }

    fun filtrarPorCliente(nombreCliente: String): List<RegistroTraslado> {
        if (nombreCliente.isBlank() || nombreCliente == "Todos") {
            return _traslados.value
        }
        return _traslados.value.filter {
            it.destino.nombre.contains(nombreCliente, ignoreCase = true)
        }
    }

    fun filtrarPorTecnico(nombreTecnico: String): List<RegistroTraslado> {
        if (nombreTecnico.isBlank() || nombreTecnico == "Todos") {
            return _traslados.value
        }
        return _traslados.value.filter {
            it.tecnicoNombre.contains(nombreTecnico, ignoreCase = true)
        }
    }

    fun filtrarPorVehiculoPatente(patente: String): List<RegistroTraslado> {
        if (patente.isBlank() || patente == "Todos") {
            return _traslados.value
        }
        return _traslados.value.filter {
            it.vehiculoPatente.equals(patente.trim(), ignoreCase = true)
        }
    }

    fun auditarCostosRentabilidad(lista: List<RegistroTraslado>): Map<String, Any> {
        var totalGasto = 0.0
        for (t in lista) {
            val costo: Double = (t.costoTotalCalculado as? Double) ?: 0.0
            totalGasto += costo
        }
        val promedio: Double = if (lista.isNotEmpty()) totalGasto / lista.size else 0.0
        val totalKm: Double = lista.map { it.kmDeclarado }.sum()

        return mapOf(
            "totalGasto" to totalGasto,
            "costoPromedio" to promedio,
            "totalKm" to totalKm,
            "cantidadViajes" to lista.size
        )
    }

    fun filtrarPorTipoVehiculo(esParticular: Boolean): List<RegistroTraslado> {
        return _traslados.value.filter { traslado ->
            val vehiculo = buscarVehiculoPorPatente(traslado.vehiculoPatente)
            vehiculo?.esParticular == esParticular
        }
    }

    fun obtenerResumenNombresYCostos(): List<String> {
        return _traslados.value.map {
            "${it.destino.nombre} - ${it.tecnicoNombre}: $${it.costoTotalCalculado.toInt()} CLP"
        }
    }

    // =========================================================================
    // Modificación y Mantenedores
    // =========================================================================

    fun agregarTraslado(traslado: RegistroTraslado) {
        _traslados.update { actual ->
            listOf(traslado) + actual
        }
        repositoryScope.launch {
            try {
                trasladoDao?.insertar(traslado.aEntidadRoom())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun validarTraslado(idTraslado: String, aprobado: Boolean) {
        val nuevoEstado = if (aprobado) "APROBADO" else "OBSERVADO"
        _traslados.update { actual ->
            actual.map {
                if (it.id == idTraslado) {
                    it.copy(
                        estadoValidacion = nuevoEstado,
                        validadoPorJefe = aprobado
                    )
                } else {
                    it
                }
            }
        }
        repositoryScope.launch {
            try {
                trasladoDao?.actualizarValidacion(idTraslado, nuevoEstado, aprobado)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun agregarVehiculo(vehiculo: Vehiculo) {
        _vehiculos.update { actual ->
            actual + vehiculo
        }
    }

    fun agregarDestino(destino: DestinoClinica) {
        _destinos.update { actual ->
            actual + destino
        }
    }

    fun sincronizarPendientes() {
        _traslados.update { actual ->
            actual.map {
                if (!it.sincronizado) it.copy(sincronizado = true) else it
            }
        }
        repositoryScope.launch {
            try {
                trasladoDao?.sincronizarPendientes()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // =========================================================================
    // Autenticación Asíncrona con delay(2000L) y Roles Estrictos
    // =========================================================================

    suspend fun autenticarUsuario(usuario: String, contrasena: String): ResultadoLogin {
        delay(timeMillis = 2000L)
        val userTrim = usuario.trim().lowercase()
        val passTrim = contrasena.trim()

        return when {
            userTrim == "admin" && passTrim == "1234" -> {
                ResultadoLogin.Exito(
                    perfil = PerfilUsuario(
                        nombreUsuario = "Administrador TEQMED",
                        email = "admin@teqmed.cl",
                        rol = "ADMIN"
                    )
                )
            }
            userTrim == "trabajador" && passTrim == "1234" -> {
                ResultadoLogin.Exito(
                    perfil = PerfilUsuario(
                        nombreUsuario = "Carlos Muñoz Ramos",
                        email = "c.munoz@teqmed.cl",
                        rol = "TRABAJADOR"
                    )
                )
            }
            else -> {
                ResultadoLogin.Error("Credenciales incorrectas")
            }
        }
    }
}
