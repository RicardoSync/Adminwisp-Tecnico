package softwarescobedo.com.mx.app_tecnico.ui.resolver

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import softwarescobedo.com.mx.app_tecnico.data.SettingsRepository
import softwarescobedo.com.mx.app_tecnico.data.TechnicianSettings
import softwarescobedo.com.mx.app_tecnico.data.TicketRepository

data class ResolverTicketUiState(
    val ticketId: Int = 0,
    val inputDescripcion: String = "",
    val selectedImageUris: List<Uri> = emptyList(),
    val isResolving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isResolvedSuccess: Boolean = false,
    val settings: TechnicianSettings = TechnicianSettings()
)

class ResolverTicketViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val ticketRepository = TicketRepository()

    private val _uiState = MutableStateFlow(ResolverTicketUiState())
    val uiState: StateFlow<ResolverTicketUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    fun initTicketId(ticketId: Int) {
        _uiState.update { it.copy(ticketId = ticketId) }
    }

    fun onDescripcionChange(newValue: String) {
        _uiState.update { it.copy(inputDescripcion = newValue, errorMessage = null) }
    }

    fun onImagesSelected(uris: List<Uri>) {
        _uiState.update { currentState ->
            val updatedList = (currentState.selectedImageUris + uris).distinct()
            currentState.copy(selectedImageUris = updatedList, errorMessage = null)
        }
    }

    fun removeImage(uri: Uri) {
        _uiState.update { currentState ->
            val updatedList = currentState.selectedImageUris.filter { it != uri }
            currentState.copy(selectedImageUris = updatedList)
        }
    }

    /**
     * Ejecuta la resolución del ticket mediante la API POST multipart.
     * Ambas cosas (descripción e imagen) son OBLIGATORIAS.
     */
    fun resolveTicket(context: Context) {
        val state = _uiState.value
        val descripcionTrim = state.inputDescripcion.trim()

        // 1. VALIDACIÓN OBLIGATORIA DE DESCRIPCIÓN
        if (descripcionTrim.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "La explicación de la solución técnica es OBLIGATORIA.")
            }
            return
        }

        // 2. VALIDACIÓN OBLIGATORIA DE EVIDENCIA (AL MENOS 1 IMAGEN)
        if (state.selectedImageUris.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Debes seleccionar al menos UNA imagen de evidencia OBLIGATORIAMENTE.")
            }
            return
        }

        val settings = state.settings
        if (settings.subdominio.isBlank() || settings.token.isBlank() || settings.idUsuario.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Falta configurar credenciales en Ajustes para enviar la solución.")
            }
            return
        }

        _uiState.update { it.copy(isResolving = true, errorMessage = null) }

        viewModelScope.launch {
            val result = ticketRepository.resolveTicket(
                baseUrl = settings.urlBase,
                subdominio = settings.subdominio,
                token = settings.token,
                idTecnico = settings.idUsuario,
                idTicket = state.ticketId,
                descripcion = descripcionTrim,
                imageUris = state.selectedImageUris,
                context = context
            )

            result.fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(
                            isResolving = false,
                            isResolvedSuccess = true,
                            successMessage = response.message ?: "¡El ticket #${state.ticketId} se ha marcado como resuelto exitosamente!"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isResolving = false,
                            errorMessage = "Error al resolver el ticket: ${error.localizedMessage}"
                        )
                    }
                }
            )
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
