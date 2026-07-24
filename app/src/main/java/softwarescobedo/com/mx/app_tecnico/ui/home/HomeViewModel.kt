package softwarescobedo.com.mx.app_tecnico.ui.home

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
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isConfigured: Boolean = false,
    val currentSettings: TechnicianSettings = TechnicianSettings(),
    
    // Métricas calculadas dinámicamente desde el JSON
    val totalTickets: Int = 0,
    val resueltosCount: Int = 0,
    val emergenciaCount: Int = 0,
    val prioridadCount: Int = 0,
    val normalCount: Int = 0,
    val pendientesCount: Int = 0,
    
    // Porcentajes para gráficos/barras de distribución
    val resueltosPct: Float = 0f,
    val emergenciaPct: Float = 0f,
    val prioridadPct: Float = 0f,
    val normalPct: Float = 0f,
    
    val ticketsList: List<TicketDto> = emptyList(),
    val lastUpdated: String? = null
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val ticketRepository = TicketRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Escuchar los ajustes del usuario y cargar métricas cuando estén disponibles
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                val hasConfig = settings.subdominio.isNotBlank() &&
                                settings.token.isNotBlank() &&
                                settings.idUsuario.isNotBlank()

                _uiState.update { 
                    it.copy(
                        isConfigured = hasConfig,
                        currentSettings = settings
                    )
                }

                if (hasConfig) {
                    refreshMetrics()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Falta configurar Subdominio, Token o ID Usuario en Ajustes."
                        )
                    }
                }
            }
        }
    }

    /**
     * Consulta la API dinámica y calcula el desglose de métricas
     */
    fun refreshMetrics() {
        val settings = _uiState.value.currentSettings
        if (settings.subdominio.isBlank() || settings.token.isBlank() || settings.idUsuario.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Falta configurar Subdominio, Token o ID Usuario en la pantalla Ajustes."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = ticketRepository.fetchTickets(
                baseUrl = settings.urlBase,
                subdominio = settings.subdominio,
                token = settings.token,
                idTecnico = settings.idUsuario
            )

            result.fold(
                onSuccess = { response ->
                    val tickets = response.data ?: emptyList()
                    val total = response.total ?: tickets.size

                    // Conteo dinámico por prioridad / estado
                    val resueltos = tickets.count { 
                        it.prioridad?.lowercase() == "resuelto" || !it.fechaFinal.isNull_or_blank()
                    }
                    val emergencia = tickets.count { 
                        it.prioridad?.lowercase() == "emergencia" && it.fechaFinal.isNull_or_blank()
                    }
                    val prioridadAlta = tickets.count { 
                        it.prioridad?.lowercase() == "prioridad" && it.fechaFinal.isNull_or_blank()
                    }
                    val normal = tickets.count { 
                        (it.prioridad?.lowercase() == "normal" || it.prioridad.isNull_or_blank()) && it.fechaFinal.isNull_or_blank()
                    }
                    val pendientes = (total - resueltos).coerceAtLeast(0)

                    // Cálculo de porcentajes para gráfico de distribución
                    val safeTotal = if (total > 0) total.toFloat() else 1f
                    val pctResueltos = (resueltos / safeTotal) * 100f
                    val pctEmergencia = (emergencia / safeTotal) * 100f
                    val pctPrioridad = (prioridadAlta / safeTotal) * 100f
                    val pctNormal = (normal / safeTotal) * 100f

                    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val currentTime = timeFormat.format(Date())

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            totalTickets = total,
                            resueltosCount = resueltos,
                            emergenciaCount = emergencia,
                            prioridadCount = prioridadAlta,
                            normalCount = normal,
                            pendientesCount = pendientes,
                            resueltosPct = pctResueltos,
                            emergenciaPct = pctEmergencia,
                            prioridadPct = pctPrioridad,
                            normalPct = pctNormal,
                            ticketsList = tickets,
                            lastUpdated = currentTime
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se pudieron obtener las métricas: ${error.localizedMessage ?: "Error de conexión"}"
                        )
                    }
                }
            )
        }
    }

    private fun String?.isNull_or_blank(): Boolean = this == null || this.trim().isEmpty()
}
