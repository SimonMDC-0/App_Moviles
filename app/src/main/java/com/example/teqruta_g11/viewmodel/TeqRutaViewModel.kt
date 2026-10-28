package com.example.teqruta_g11.viewmodel



import android.app.Application

import android.net.Uri

import androidx.lifecycle.AndroidViewModel

import androidx.lifecycle.viewModelScope

import com.example.teqruta_g11.data.EstadoDataStore

import com.example.teqruta_g11.data.RepositorioTeqRuta

import com.example.teqruta_g11.model.DestinoClinica

import com.example.teqruta_g11.model.Empleado

import com.example.teqruta_g11.model.PerfilUsuario

import com.example.teqruta_g11.model.RegistroTraslado

import com.example.teqruta_g11.model.ResultadoLogin

import com.example.teqruta_g11.model.TrasladoErrores

import com.example.teqruta_g11.model.TrasladoUiState

import com.example.teqruta_g11.model.Vehiculo

import kotlinx.coroutines.delay

import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.StateFlow

import kotlinx.coroutines.flow.asStateFlow

import kotlinx.coroutines.flow.first

import kotlinx.coroutines.flow.update

import kotlinx.coroutines.launch

import java.util.Locale



/**

 * ViewModel principal de TeqRuta. Integra arquitectura MVVM, persistencia en DataStore,

 * autenticación asíncrona, gestión de formularios reactivos y mantenedores administrativos.

 */

class TeqRutaViewModel(application: Application) : AndroidViewModel(application) {



    private val repositorio = RepositorioTeqRuta.getInstance(context = application)

    private val dataStore = EstadoDataStore(context = application)



    // Catastros reactivos expuestos

    val vehiculos: StateFlow<List<Vehiculo>> = repositorio.vehiculos

    val destinos: StateFlow<List<DestinoClinica>> = repositorio.destinos

    val traslados: StateFlow<List<RegistroTraslado>> = repositorio.traslados



    // =========================================================================

    // Estado de Autenticación y Perfil de Usuario

    // =========================================================================



    private val _usuarioAutenticado = MutableStateFlow<PerfilUsuario?>(null)

    val usuarioAutenticado: StateFlow<PerfilUsuario?> = _usuarioAutenticado.asStateFlow()



    private val _empleadoActual = MutableStateFlow<Empleado?>(null)

    val empleadoActual: StateFlow<Empleado?> = _empleadoActual.asStateFlow()



    private val _estadoLogin = MutableStateFlow<ResultadoLogin?>(null)

    val estadoLogin: StateFlow<ResultadoLogin?> = _estadoLogin.asStateFlow()



    suspend fun autenticarUsuario(usuario: String, contrasena: String): ResultadoLogin {

        _estadoLogin.value = ResultadoLogin.Autenticando

        val resultado = repositorio.autenticarUsuario(usuario, contrasena)

        _estadoLogin.value = resultado



        if (resultado is ResultadoLogin.Exito) {

            _usuarioAutenticado.value = resultado.perfil



            // Instancia de la jerarquía POO según rol

            val sueldo = if (resultado.perfil.rol == "ADMIN") 1200000.0 else 850000.0

            val cargo = if (resultado.perfil.rol == "ADMIN") "Jefe de Servicio Técnico y Operaciones" else "Técnico Especialista en Equipamiento Médico"

            _empleadoActual.value = Empleado(

                nombre = resultado.perfil.nombreUsuario,

                edad = if (resultado.perfil.rol == "ADMIN") 42 else 34,

                rol = cargo,

                salario = sueldo

            )



            // Actualiza el nombre del técnico en el formulario

            if (resultado.perfil.rol == "TRABAJADOR") {

                _estadoFormulario.update {

                    it.copy(

                        tecnicoNombre = resultado.perfil.nombreUsuario,

                        correoTecnico = resultado.perfil.email

                    )

                }

            }

        }

        return resultado

    }



    fun cerrarSesion() {

        _usuarioAutenticado.value = null

        _empleadoActual.value = null

        _estadoLogin.value = null

    }



    // =========================================================================

    // Formulario de Registro de Traslados (Técnico / Trabajador)

    // =========================================================================



    private val _estadoFormulario = MutableStateFlow(TrasladoUiState())

    val estadoFormulario: StateFlow<TrasladoUiState> = _estadoFormulario.asStateFlow()



    // Último traslado registrado en la sesión

    private val _ultimoTrasladoRegistrado = MutableStateFlow<RegistroTraslado?>(null)

    val ultimoTrasladoRegistrado: StateFlow<RegistroTraslado?> = _ultimoTrasladoRegistrado.asStateFlow()



    fun onTecnicoNombreChange(valor: String) {

        _estadoFormulario.update {

            it.copy(tecnicoNombre = valor, errores = it.errores.copy(tecnicoNombre = null))

        }

    }



    fun onCorreoTecnicoChange(valor: String) {

        _estadoFormulario.update {

            it.copy(correoTecnico = valor, errores = it.errores.copy(correoTecnico = null))

        }

    }



    fun onClaveAutorizacionChange(valor: String) {

        _estadoFormulario.update {

            it.copy(claveAutorizacion = valor, errores = it.errores.copy(claveAutorizacion = null))

        }

    }



    fun onDestinoChange(idDestino: String) {

        _estadoFormulario.update {

            it.copy(destinoSeleccionado = idDestino, errores = it.errores.copy(destinoSeleccionado = null))

        }

    }



    fun onVehiculoChange(patente: String) {

        _estadoFormulario.update {

            it.copy(vehiculoPatente = patente)

        }

    }



    fun onHoraInicioChange(hora: String) {
        _estadoFormulario.update { it.copy(horaInicio = hora, errores = it.errores.copy(horaInicio = null)) }
    }

    fun onHoraFinChange(hora: String) {
        _estadoFormulario.update { it.copy(horaFin = hora, errores = it.errores.copy(horaFin = null)) }
    }

    fun onOdometroInicialChange(km: String) {
        _estadoFormulario.update { actual ->
            val odoIni = km.toDoubleOrNull()
            val odoFin = actual.odometroFinal.toDoubleOrNull()
            val errorOdoFin = if (odoIni != null && odoFin != null && odoFin < odoIni) {
                "El odómetro final no puede ser menor al inicial"
            } else null
            val calcKm = if (odoIni != null && odoFin != null && odoFin >= odoIni) {
                String.format(Locale.US, "%.1f", odoFin - odoIni)
            } else {
                actual.kmDeclarado
            }
            actual.copy(
                odometroInicial = km,
                kmDeclarado = calcKm,
                errores = actual.errores.copy(
                    odometroInicial = null,
                    odometroFinal = errorOdoFin,
                    kmDeclarado = null
                )
            )
        }
    }

    fun onOdometroFinalChange(km: String) {
        _estadoFormulario.update { actual ->
            val odoIni = actual.odometroInicial.toDoubleOrNull()
            val odoFin = km.toDoubleOrNull()
            val errorOdoFin = if (odoIni != null && odoFin != null && odoFin < odoIni) {
                "El odómetro final no puede ser menor al inicial"
            } else null
            val calcKm = if (odoIni != null && odoFin != null && odoFin >= odoIni) {
                String.format(Locale.US, "%.1f", odoFin - odoIni)
            } else {
                actual.kmDeclarado
            }
            actual.copy(
                odometroFinal = km,
                kmDeclarado = calcKm,
                errores = actual.errores.copy(
                    odometroFinal = errorOdoFin,
                    kmDeclarado = null
                )
            )
        }
    }



    fun onKmDeclaradoChange(km: String) {

        _estadoFormulario.update {

            it.copy(kmDeclarado = km, errores = it.errores.copy(kmDeclarado = null))

        }

    }



    fun onConfirmaDatosChange(confirma: Boolean) {

        _estadoFormulario.update { it.copy(confirmaDatosVeridicos = confirma) }

    }



    fun onImagenUriChange(uri: Uri?) {

        _estadoFormulario.update { it.copy(imagenUri = uri) }

        _imagenPerfilUri.value = uri

    }



    fun validarFormulario(): Boolean {
        val actual = _estadoFormulario.value

        val errorNombre = if (actual.tecnicoNombre.isBlank()) "El nombre del técnico es obligatorio" else null
        val errorCorreo = if (!actual.correoTecnico.contains("@") || actual.correoTecnico.isBlank()) {
            "Ingrese un correo corporativo válido"
        } else null
        // Clave de confirmación eliminada del formulario para agilizar el registro en terreno
        val errorClave: String? = null
        val errorDestino = if (actual.destinoSeleccionado.isBlank()) {
            "Debe seleccionar una clínica u hospital de destino"
        } else null
        val errorVehiculo = if (actual.vehiculoPatente.isBlank()) {
            "Debe seleccionar una camioneta o vehículo asignado"
        } else null

        // Formato estricto 00:00 (HH:mm)
        val horaRegex = Regex("""^([01]\d|2[0-3]):[0-5]\d$""")
        val errorHoraInicio = when {
            actual.horaInicio.isBlank() -> "Ingrese hora de inicio (00:00)"
            !horaRegex.matches(actual.horaInicio) -> "Formato debe ser 00:00 (ej: 08:30)"
            else -> null
        }
        val errorHoraFin = when {
            actual.horaFin.isBlank() -> "Ingrese hora de término (00:00)"
            !horaRegex.matches(actual.horaFin) -> "Formato debe ser 00:00 (ej: 10:15)"
            else -> null
        }

        val odoIniVal = actual.odometroInicial.toDoubleOrNull()
        val odoFinVal = actual.odometroFinal.toDoubleOrNull()
        val errorOdoIni = if (actual.odometroInicial.isNotBlank() && odoIniVal == null) {
            "El odómetro inicial debe ser numérico"
        } else null
        // Regla: El odómetro final no puede ser menor al inicial
        val errorOdoFin = if (actual.odometroFinal.isNotBlank()) {
            if (odoFinVal == null) {
                "El odómetro final debe ser numérico"
            } else if (odoIniVal != null && odoFinVal < odoIniVal) {
                "El odómetro final no puede ser menor al inicial"
            } else null
        } else if (actual.odometroInicial.isNotBlank() && actual.odometroFinal.isBlank()) {
            "Ingrese el odómetro final"
        } else null

        val kmValor = actual.kmDeclarado.toDoubleOrNull()
        val errorKm = if (kmValor == null || kmValor <= 0.0) {
            "Ingrese un kilometraje válido mayor a 0 km"
        } else null

        val errores = TrasladoErrores(
            tecnicoNombre = errorNombre,
            correoTecnico = errorCorreo,
            claveAutorizacion = errorClave,
            destinoSeleccionado = errorDestino,
            vehiculoPatente = errorVehiculo,
            odometroInicial = errorOdoIni,
            odometroFinal = errorOdoFin,
            kmDeclarado = errorKm,
            horaInicio = errorHoraInicio,
            horaFin = errorHoraFin
        )

        val hayErrores = listOfNotNull(
            errores.tecnicoNombre,
            errores.correoTecnico,
            errores.destinoSeleccionado,
            errores.vehiculoPatente,
            errores.odometroInicial,
            errores.odometroFinal,
            errores.kmDeclarado,
            errores.horaInicio,
            errores.horaFin
        ).isNotEmpty() || !actual.confirmaDatosVeridicos

        _estadoFormulario.update { it.copy(errores = errores) }

        return !hayErrores
    }



    // =========================================================================

    // Cálculos de Negocio Centralizados y Auditables

    // =========================================================================



    fun obtenerDestinoSeleccionado(): DestinoClinica? {

        val id = _estadoFormulario.value.destinoSeleccionado

        if (id.isBlank()) return null

        return destinos.value.find { it.id == id }

    }



    fun obtenerVehiculoSeleccionado(): Vehiculo? {

        val pat = _estadoFormulario.value.vehiculoPatente

        if (pat.isBlank()) return null

        return vehiculos.value.find { it.patente == pat }

    }



    fun obtenerTarifaParaVehiculo(vehiculo: Vehiculo?): Double {

        return if (vehiculo?.esParticular == true) _tarifa95.value else _tarifaDiesel.value

    }



    fun obtenerTarifaCombustibleActual(): Double {

        val vehiculo = obtenerVehiculoSeleccionado()

        return obtenerTarifaParaVehiculo(vehiculo)

    }



    fun calcularCostoTrasladoActual(): Double {

        val km = _estadoFormulario.value.kmDeclarado.toDoubleOrNull() ?: 0.0

        val vehiculo = obtenerVehiculoSeleccionado() ?: return 0.0

        val destino = obtenerDestinoSeleccionado() ?: return 0.0

        val tarifa = obtenerTarifaParaVehiculo(vehiculo)



        val rendimiento = if (vehiculo.rendimientoKmPorLitro > 0.0) vehiculo.rendimientoKmPorLitro else 12.0

        val costoCombustible = (km / rendimiento) * tarifa

        return costoCombustible + destino.costoPeaje

    }



    fun calcularDesviacionActual(): Double {

        val km = _estadoFormulario.value.kmDeclarado.toDoubleOrNull() ?: 0.0

        val destino = obtenerDestinoSeleccionado() ?: return 0.0

        return km - destino.distanciaOficialKm

    }



    fun confirmarYGuardarTraslado(): RegistroTraslado? {

        if (!validarFormulario()) return null



        val actual = _estadoFormulario.value

        val destino = obtenerDestinoSeleccionado() ?: return null

        val vehiculo = obtenerVehiculoSeleccionado() ?: return null

        val km = actual.kmDeclarado.toDoubleOrNull() ?: 0.0

        val tarifa = obtenerTarifaParaVehiculo(vehiculo)

        val costo = calcularCostoTrasladoActual()

        val desviacion = calcularDesviacionActual()

        val estaOffline = _modoOfflineActivo.value ?: false



        val nuevoTraslado = RegistroTraslado(

            id = "TR-${System.currentTimeMillis().toString().takeLast(6)}",

            tecnicoNombre = actual.tecnicoNombre,

            vehiculoPatente = vehiculo.patente,

            destino = destino,

            horaInicio = actual.horaInicio.ifBlank { "08:30" },

            horaFin = actual.horaFin.ifBlank { "10:00" },

            kmDeclarado = km,

            tarifaCombustibleLitro = tarifa,

            costoTotalCalculado = costo,

            desviacionKm = desviacion,

            estadoValidacion = "PENDIENTE",

            validadoPorJefe = false,

            sincronizado = !estaOffline,

            evidenciaUri = actual.imagenUri?.toString(),

            odometroInicial = actual.odometroInicial.toDoubleOrNull(),

            odometroFinal = actual.odometroFinal.toDoubleOrNull(),
            coordenadasGps = actual.coordenadasGps

        )



        repositorio.agregarTraslado(nuevoTraslado)

        _ultimoTrasladoRegistrado.value = nuevoTraslado

        return nuevoTraslado

    }



    fun limpiarFormulario() {
        val usuario = _usuarioAutenticado.value
        _estadoFormulario.value = TrasladoUiState(
            tecnicoNombre = usuario?.nombreUsuario ?: "",
            correoTecnico = usuario?.email ?: "",
            horaInicio = "08:00",
            horaFin = "10:00"
        )
    }



    // =========================================================================

    // Cámara y Galería

    // =========================================================================



    private val _imagenPerfilUri = MutableStateFlow<Uri?>(null)

    val imagenPerfilUri: StateFlow<Uri?> = _imagenPerfilUri.asStateFlow()



    fun actualizarImagen(uri: Uri?) {

        _imagenPerfilUri.value = uri

        _estadoFormulario.update { it.copy(imagenUri = uri) }

    }

    fun onCoordenadasGpsChange(coordenadas: String?) {
        _estadoFormulario.update { it.copy(coordenadasGps = coordenadas) }
    }




    // =========================================================================

    // Modo Offline y DataStore

    // =========================================================================



    private val _modoOfflineActivo = MutableStateFlow<Boolean?>(null)

    val modoOfflineActivo: StateFlow<Boolean?> = _modoOfflineActivo.asStateFlow()



    private val _mostrarMensaje = MutableStateFlow(false)

    val mostrarMensaje: StateFlow<Boolean> = _mostrarMensaje.asStateFlow()



    private val _tarifa95 = MutableStateFlow(1310.0)

    val tarifa95: StateFlow<Double> = _tarifa95.asStateFlow()



    private val _tarifaDiesel = MutableStateFlow(1080.0)

    val tarifaDiesel: StateFlow<Double> = _tarifaDiesel.asStateFlow()



    private val _tarifaCombustible = MutableStateFlow(1080.0)

    val tarifaCombustible: StateFlow<Double> = _tarifaCombustible.asStateFlow()



    init {

        cargarEstado()

    }



    fun cargarEstado() {

        viewModelScope.launch {

            delay(timeMillis = 1500L)

            val guardado = dataStore.obtenerEstado().first() ?: false

            _modoOfflineActivo.value = guardado



            val t95 = dataStore.obtenerTarifa95().first() ?: 1310.0

            val tDiesel = dataStore.obtenerTarifaDiesel().first() ?: 1080.0

            _tarifa95.value = t95

            _tarifaDiesel.value = tDiesel

            _tarifaCombustible.value = tDiesel

        }

    }



    fun alternarModoOffline() {

        viewModelScope.launch {

            val nuevoValor = !(_modoOfflineActivo.value ?: false)

            dataStore.guardarEstado(nuevoValor)

            _modoOfflineActivo.value = nuevoValor



            if (!nuevoValor) {

                repositorio.sincronizarPendientes()

            }



            _mostrarMensaje.value = true

            delay(timeMillis = 2000L)

            _mostrarMensaje.value = false

        }

    }



    fun actualizarTarifasCombustibles(nuevaTarifa95: Double, nuevaTarifaDiesel: Double) {

        viewModelScope.launch {

            if (nuevaTarifa95 > 0 && nuevaTarifaDiesel > 0) {

                dataStore.guardarTarifasCombustibles(nuevaTarifa95, nuevaTarifaDiesel)

                _tarifa95.value = nuevaTarifa95

                _tarifaDiesel.value = nuevaTarifaDiesel

                _tarifaCombustible.value = nuevaTarifaDiesel

                _mostrarMensaje.value = true

                delay(timeMillis = 2000L)

                _mostrarMensaje.value = false

            }

        }

    }



    fun actualizarTarifaCombustible(nuevaTarifa: Double) {

        actualizarTarifasCombustibles(nuevaTarifa, nuevaTarifa)

    }



    // =========================================================================

    // Operaciones del Administrador / Jefatura / Finanzas

    // =========================================================================



    fun validarTraslado(idTraslado: String, aprobado: Boolean) {

        repositorio.validarTraslado(idTraslado, aprobado)

    }



    fun agregarVehiculo(patente: String, modelo: String, esParticular: Boolean, rendimiento: Double) {

        if (patente.isNotBlank() && modelo.isNotBlank() && rendimiento > 0) {

            val v = Vehiculo(patente.trim().uppercase(), modelo.trim(), esParticular, rendimiento)

            repositorio.agregarVehiculo(v)

        }

    }



    fun agregarDestino(nombre: String, ciudad: String, ubicacion: String, distanciaKm: Double, peaje: Double) {

        if (nombre.isNotBlank() && ciudad.isNotBlank() && distanciaKm > 0) {

            val id = "CLIN-${System.currentTimeMillis().toString().takeLast(3)}"

            val d = DestinoClinica(id, nombre.trim(), ciudad.trim(), ubicacion.trim(), distanciaKm, peaje)

            repositorio.agregarDestino(d)

        }

    }



    fun buscarTrasladoPorId(id: String): RegistroTraslado? {

        return repositorio.buscarTrasladoPorId(id)

    }



    fun obtenerGastoTotal(lista: List<RegistroTraslado>): Double {

        return repositorio.calcularGastoTotal(lista)

    }



    fun obtenerCostoPromedio(lista: List<RegistroTraslado>): Double {

        return repositorio.calcularCostoPromedio(lista)

    }



    fun filtrarPorCliente(cliente: String): List<RegistroTraslado> {

        return repositorio.filtrarPorCliente(cliente)

    }



    fun filtrarPorTecnico(tecnico: String): List<RegistroTraslado> {

        return repositorio.filtrarPorTecnico(tecnico)

    }



    fun filtrarPorVehiculoPatente(patente: String): List<RegistroTraslado> {

        return repositorio.filtrarPorVehiculoPatente(patente)

    }



    fun auditarCostosRentabilidad(lista: List<RegistroTraslado>): Map<String, Any> {

        return repositorio.auditarCostosRentabilidad(lista)

    }



    fun filtrarPorTipoVehiculo(esParticular: Boolean): List<RegistroTraslado> {

        return repositorio.filtrarPorTipoVehiculo(esParticular)

    }

}

