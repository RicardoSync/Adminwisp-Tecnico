package softwarescobedo.com.mx.app_tecnico.ui.detalle

import android.app.Application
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
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketDetailDto

data class DetalleTicketUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val settings: TechnicianSettings = TechnicianSettings(),
    val ticketDetail: TicketDetailDto? = null
)

class DetalleTicketViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val ticketRepository = TicketRepository()

    private val _uiState = MutableStateFlow(DetalleTicketUiState())
    val uiState: StateFlow<DetalleTicketUiState> = _uiState.asStateFlow()

    private var currentTicketId: Int? = null

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                _uiState.update { it.copy(settings = settings) }
                currentTicketId?.let { loadDetail(it) }
            }
        }
    }

    fun loadTicketDetail(ticketId: Int) {
        currentTicketId = ticketId
        loadDetail(ticketId)
    }

    private fun loadDetail(ticketId: Int) {
        val settings = _uiState.value.settings
        if (settings.subdominio.isBlank() || settings.token.isBlank() || settings.idUsuario.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Falta configurar credenciales en Ajustes para ver el detalle."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = ticketRepository.fetchTicketDetail(
                baseUrl = settings.urlBase,
                subdominio = settings.subdominio,
                token = settings.token,
                idTecnico = settings.idUsuario,
                idTicket = ticketId
            )

            result.fold(
                onSuccess = { response ->
                    if (response.success && response.data != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                ticketDetail = response.data
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = response.message ?: "No se encontró el detalle del ticket."
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al cargar detalle: ${error.localizedMessage}"
                        )
                    }
                }
            )
        }
    }
}
