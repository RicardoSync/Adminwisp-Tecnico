package softwarescobedo.com.mx.app_tecnico.ui.lista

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

enum class TicketFilter(val label: String) {
    TODOS("Todos"),
    PENDIENTE("Pendiente"),
    NORMAL("Normal"),
    PRIORIDAD("Prioridad"),
    EMERGENCIA("Emergencia"),
    RESUELTO("Resuelto")
}

data class ListaUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isConfigured: Boolean = false,
    val currentSettings: TechnicianSettings = TechnicianSettings(),
    val rawTickets: List<TicketDto> = emptyList(),
    val filteredTickets: List<TicketDto> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: TicketFilter = TicketFilter.TODOS
)

class ListaViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)
    private val ticketRepository = TicketRepository()

    private val _uiState = MutableStateFlow(ListaUiState())
    val uiState: StateFlow<ListaUiState> = _uiState.asStateFlow()

    init {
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
                    loadTickets()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Falta configurar credenciales en Ajustes para ver la lista de tickets."
                        )
                    }
                }
            }
        }
    }

    /**
     * Carga y procesa los tickets desde la API real, ordenados de reciente a más viejo
     */
    fun loadTickets() {
        val settings = _uiState.value.currentSettings
        if (settings.subdominio.isBlank() || settings.token.isBlank() || settings.idUsuario.isBlank()) return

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
                    val tickets = (response.data ?: emptyList())
                        // Ordenar de reciente a más viejo por ID descendente
                        .sortedByDescending { it.id }

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = null,
                            rawTickets = tickets,
                            filteredTickets = applyFiltersAndSearch(tickets, currentState.searchQuery, currentState.activeFilter)
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No se pudieron obtener los tickets: ${error.localizedMessage}"
                        )
                    }
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = query,
                filteredTickets = applyFiltersAndSearch(currentState.rawTickets, query, currentState.activeFilter)
            )
        }
    }

    fun onFilterSelect(filter: TicketFilter) {
        _uiState.update { currentState ->
            currentState.copy(
                activeFilter = filter,
                filteredTickets = applyFiltersAndSearch(currentState.rawTickets, currentState.searchQuery, filter)
            )
        }
    }

    private fun applyFiltersAndSearch(
        list: List<TicketDto>,
        query: String,
        filter: TicketFilter
    ): List<TicketDto> {
        val q = query.trim().lowercase()

        return list.filter { ticket ->
            // 1. Filtrado por Búsqueda (ID de Ticket o Nombre de Cliente o Dirección)
            val matchesQuery = q.isEmpty() ||
                ticket.id.toString().contains(q) ||
                (ticket.nombreCliente?.lowercase()?.contains(q) == true) ||
                (ticket.direccionCliente?.lowercase()?.contains(q) == true)

            // 2. Filtrado por Estado / Prioridad
            val isResuelto = ticket.prioridad?.lowercase() == "resuelto" || !ticket.fechaFinal.isNullOrBlank()
            val matchesFilter = when (filter) {
                TicketFilter.TODOS -> true
                TicketFilter.PENDIENTE -> !isResuelto
                TicketFilter.NORMAL -> ticket.prioridad?.lowercase() == "normal" && !isResuelto
                TicketFilter.PRIORIDAD -> ticket.prioridad?.lowercase() == "prioridad" && !isResuelto
                TicketFilter.EMERGENCIA -> ticket.prioridad?.lowercase() == "emergencia" && !isResuelto
                TicketFilter.RESUELTO -> isResuelto
            }

            matchesQuery && matchesFilter
        }
    }
}
