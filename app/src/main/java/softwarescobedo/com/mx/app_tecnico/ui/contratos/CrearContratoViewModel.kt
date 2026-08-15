package softwarescobedo.com.mx.app_tecnico.ui.contratos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import softwarescobedo.com.mx.app_tecnico.data.ContractRepository
import softwarescobedo.com.mx.app_tecnico.data.SettingsRepository
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ComunidadDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ContratoCreadoDataDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.CrearContratoRequestDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.PaqueteDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ServicioExtraDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CrearContratoUiState(
    val isLoadingCatalogs: Boolean = true,
    val catalogsError: String? = null,
    val paquetes: List<PaqueteDto> = emptyList(),
    val comunidades: List<ComunidadDto> = emptyList(),
    val serviciosExtra: List<ServicioExtraDto> = emptyList(),

    // Form fields
    val nombreCompleto: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val selectedComunidad: ComunidadDto? = null,
    val selectedPaquete: PaqueteDto? = null,
    val selectedServicioExtra: ServicioExtraDto? = null,
    val dniRfc: String = "",
    val telefonoSecundario: String = "",
    val email: String = "",
    val coordenadas: String = "",
    val costoInstalacion: String = "0",
    val diaCorte: String = "25",
    val fechaContrato: String = getCurrentDateString(),
    val fechaInstalacionProgramada: String = "",
    val observaciones: String = "",

    // Submission states
    val isSubmitting: Boolean = false,
    val createdContract: ContratoCreadoDataDto? = null,
    val submitError: String? = null
)

private fun getCurrentDateString(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
}

class CrearContratoViewModel(application: Application) : AndroidViewModel(application) {

    private val contractRepository = ContractRepository()
    private val settingsRepository = SettingsRepository(application)

    private val _uiState = MutableStateFlow(CrearContratoUiState())
    val uiState: StateFlow<CrearContratoUiState> = _uiState.asStateFlow()

    init {
        loadCatalogs()
    }

    fun loadCatalogs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCatalogs = true, catalogsError = null) }
            val settings = settingsRepository.settingsFlow.first()

            val paquetesResult = contractRepository.fetchPaquetes(
                baseUrl = settings.urlBase,
                subdominio = settings.subdominio,
                token = settings.token,
                idUsuario = settings.idUsuario
            )

            val comunidadesResult = contractRepository.fetchComunidades(
                baseUrl = settings.urlBase,
                subdominio = settings.subdominio,
                token = settings.token,
                idUsuario = settings.idUsuario
            )

            val serviciosExtraResult = contractRepository.fetchServiciosExtra(
                baseUrl = settings.urlBase,
                subdominio = settings.subdominio,
                token = settings.token,
                idUsuario = settings.idUsuario
            )

            var errorMsg: String? = null
            var paquetes = emptyList<PaqueteDto>()
            var comunidades = emptyList<ComunidadDto>()
            var serviciosExtra = emptyList<ServicioExtraDto>()

            paquetesResult.onSuccess {
                paquetes = it.data ?: emptyList()
            }.onFailure { e ->
                errorMsg = e.message ?: "Error al cargar paquetes"
            }

            comunidadesResult.onSuccess {
                comunidades = it.data ?: emptyList()
            }.onFailure { e ->
                if (errorMsg == null) {
                    errorMsg = e.message ?: "Error al cargar comunidades"
                }
            }

            serviciosExtraResult.onSuccess {
                serviciosExtra = it.data ?: emptyList()
            }

            _uiState.update { current ->
                current.copy(
                    isLoadingCatalogs = false,
                    catalogsError = errorMsg,
                    paquetes = paquetes,
                    comunidades = comunidades,
                    serviciosExtra = serviciosExtra,
                    selectedPaquete = current.selectedPaquete ?: paquetes.firstOrNull(),
                    selectedComunidad = current.selectedComunidad ?: comunidades.firstOrNull()
                )
            }
        }
    }

    fun onNombreCompletoChanged(value: String) {
        _uiState.update { it.copy(nombreCompleto = value, submitError = null) }
    }

    fun onTelefonoChanged(value: String) {
        _uiState.update { it.copy(telefono = value, submitError = null) }
    }

    fun onDireccionChanged(value: String) {
        _uiState.update { it.copy(direccion = value, submitError = null) }
    }

    fun onComunidadSelected(comunidad: ComunidadDto?) {
        _uiState.update { it.copy(selectedComunidad = comunidad) }
    }

    fun onPaqueteSelected(paquete: PaqueteDto?) {
        _uiState.update { it.copy(selectedPaquete = paquete) }
    }

    fun onServicioExtraSelected(servicioExtra: ServicioExtraDto?) {
        _uiState.update { it.copy(selectedServicioExtra = servicioExtra) }
    }

    fun onDniRfcChanged(value: String) {
        _uiState.update { it.copy(dniRfc = value) }
    }

    fun onTelefonoSecundarioChanged(value: String) {
        _uiState.update { it.copy(telefonoSecundario = value) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value) }
    }

    fun onCoordenadasChanged(value: String) {
        _uiState.update { it.copy(coordenadas = value) }
    }

    fun onCostoInstalacionChanged(value: String) {
        _uiState.update { it.copy(costoInstalacion = value) }
    }

    fun onDiaCorteChanged(value: String) {
        _uiState.update { it.copy(diaCorte = value) }
    }

    fun onFechaContratoChanged(value: String) {
        _uiState.update { it.copy(fechaContrato = value) }
    }

    fun onFechaInstalacionProgramadaChanged(value: String) {
        _uiState.update { it.copy(fechaInstalacionProgramada = value) }
    }

    fun onObservacionesChanged(value: String) {
        _uiState.update { it.copy(observaciones = value) }
    }

    fun clearError() {
        _uiState.update { it.copy(submitError = null) }
    }

    fun resetForm() {
        _uiState.update { current ->
            CrearContratoUiState(
                isLoadingCatalogs = false,
                paquetes = current.paquetes,
                comunidades = current.comunidades,
                serviciosExtra = current.serviciosExtra,
                selectedPaquete = current.paquetes.firstOrNull(),
                selectedComunidad = current.comunidades.firstOrNull()
            )
        }
    }

    fun crearContrato() {
        val state = _uiState.value

        // Validation
        if (state.nombreCompleto.isBlank()) {
            _uiState.update { it.copy(submitError = "El campo 'Nombre Completo' es requerido.") }
            return
        }
        if (state.telefono.isBlank()) {
            _uiState.update { it.copy(submitError = "El campo 'Teléfono' es requerido.") }
            return
        }
        if (state.direccion.isBlank()) {
            _uiState.update { it.copy(submitError = "El campo 'Dirección' es requerido.") }
            return
        }
        val paquete = state.selectedPaquete
        if (paquete == null) {
            _uiState.update { it.copy(submitError = "Debe seleccionar un paquete.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            val settings = settingsRepository.settingsFlow.first()
            val userId = settings.idUsuario.trim().toIntOrNull() ?: 0

            val request = CrearContratoRequestDto(
                token = settings.token,
                subdominio = settings.subdominio,
                idUsuario = userId,
                nombreCompleto = state.nombreCompleto.trim(),
                telefono = state.telefono.trim(),
                direccion = state.direccion.trim(),
                idPaquete = paquete.id,
                idComunidad = state.selectedComunidad?.id,
                dniRfc = state.dniRfc.trim().ifEmpty { null },
                telefonoSecundario = state.telefonoSecundario.trim().ifEmpty { null },
                email = state.email.trim().ifEmpty { null },
                coordenadas = state.coordenadas.trim().ifEmpty { null },
                idServicioExtra = state.selectedServicioExtra?.id,
                costoInstalacion = state.costoInstalacion.toDoubleOrNull() ?: 0.0,
                diaCorte = state.diaCorte.toIntOrNull() ?: 25,
                fechaContrato = state.fechaContrato.trim().ifEmpty { getCurrentDateString() },
                fechaInstalacionProgramada = state.fechaInstalacionProgramada.trim().ifEmpty { null },
                observaciones = state.observaciones.trim().ifEmpty { null }
            )

            val result = contractRepository.crearContrato(
                baseUrl = settings.urlBase,
                request = request
            )

            result.onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        createdContract = response.data,
                        submitError = null
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = exception.message ?: "Ocurrió un error al crear el contrato."
                    )
                }
            }
        }
    }
}
