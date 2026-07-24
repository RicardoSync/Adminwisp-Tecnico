package softwarescobedo.com.mx.app_tecnico.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketDto
import softwarescobedo.com.mx.app_tecnico.ui.lista.ListaUiState
import softwarescobedo.com.mx.app_tecnico.ui.lista.ListaViewModel
import softwarescobedo.com.mx.app_tecnico.ui.lista.TicketFilter
import softwarescobedo.com.mx.app_tecnico.ui.theme.App_TecnicoTheme

@Composable
fun ListaScreen(
    viewModel: ListaViewModel = viewModel(),
    onTicketClick: (ticketId: Int) -> Unit = {},
    onNavigateToAjustes: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    ListaTicketsContent(
        state = state,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onFilterSelect = viewModel::onFilterSelect,
        onRefresh = viewModel::loadTickets,
        onTicketClick = onTicketClick,
        onNavigateToAjustes = onNavigateToAjustes
    )
}

@Composable
fun ListaTicketsContent(
    state: ListaUiState,
    onSearchQueryChange: (String) -> Unit = {},
    onFilterSelect: (TicketFilter) -> Unit = {},
    onRefresh: () -> Unit = {},
    onTicketClick: (Int) -> Unit = {},
    onNavigateToAjustes: () -> Unit = {}
) {
    // Estado para controlar la visibilidad del menú de búsqueda y filtros
    var isFilterMenuVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // --- ENCABEZADO COMPACTO CON MENÚ DE BÚSQUEDA / FILTROS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tickets (${state.filteredTickets.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Botón de menú de puntos/filtros para desplegar u ocultar la búsqueda y chips
                IconButton(onClick = { isFilterMenuVisible = !isFilterMenuVisible }) {
                    Icon(
                        imageVector = if (isFilterMenuVisible) Icons.Default.Close else Icons.Default.FilterList,
                        contentDescription = "Filtros y Búsqueda",
                        tint = if (isFilterMenuVisible || state.activeFilter != TicketFilter.TODOS || state.searchQuery.isNotEmpty()) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onSurface
                    )
                }

                // Botón de refrescar
                IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                }
            }
        }

        // --- MENÚ DESPLEGABLE: BARRA DE BÚSQUEDA Y FILTROS (OCULTO POR DEFECTO) ---
        AnimatedVisibility(
            visible = isFilterMenuVisible,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Campo de Búsqueda
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Buscar por ID (ej. 13) o Cliente...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                // Chips de Filtrado Horizontal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TicketFilter.entries.forEach { filter ->
                        val isSelected = state.activeFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { onFilterSelect(filter) },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // --- BANNER DE ERROR ---
        if (state.errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = state.errorMessage,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    OutlinedButton(onClick = onNavigateToAjustes) { Text("Ajustes") }
                }
            }
        }

        // --- LISTA DE TICKETS REALES (APROVECHA EL 100% DEL ESPACIO VERTICAL) ---
        if (state.filteredTickets.isEmpty() && !state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.rawTickets.isEmpty()) "No hay tickets asignados a este técnico." else "No se encontraron tickets con los filtros aplicados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = state.filteredTickets,
                    key = { it.id }
                ) { ticket ->
                    RealTicketItem(
                        ticket = ticket,
                        onClick = { onTicketClick(ticket.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RealTicketItem(
    ticket: TicketDto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ticket #${ticket.id}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 15.sp
                )

                EstadoPrioridadBadge(prioridad = ticket.prioridad ?: "normal", fechaFinal = ticket.fechaFinal)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ticket.nombreCliente?.ifEmpty { "Cliente ID ${ticket.idCliente}" } ?: "Cliente ID ${ticket.idCliente}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!ticket.direccionCliente.isNull_or_blank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = ticket.direccionCliente!!.trim(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Router,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = ticket.nombrePlan ?: "Plan WISP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Ver detalle",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun EstadoPrioridadBadge(prioridad: String, fechaFinal: String?) {
    val isResuelto = prioridad.lowercase() == "resuelto" || !fechaFinal.isNull_or_blank()
    val (bgColor, textColor, label) = when {
        isResuelto -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Resuelto")
        prioridad.lowercase() == "emergencia" -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), "Emergencia")
        prioridad.lowercase() == "prioridad" -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Prioridad")
        else -> Triple(Color(0xFFE3F2FD), Color(0xFF0D47A1), "Normal")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun String?.isNull_or_blank(): Boolean = this == null || this.trim().isEmpty()

@Preview(showBackground = true)
@Composable
fun ListaScreenPreview() {
    App_TecnicoTheme {
        ListaTicketsContent(
            state = ListaUiState(
                rawTickets = listOf(
                    TicketDto(
                        id = 14,
                        nombreCliente = "Jaime Daniel Pedroza Contador",
                        direccionCliente = "Calle Isabel la Catolica #6A",
                        nombrePlan = "PLAN PREMIUM 200 MEGAS",
                        prioridad = "resuelto",
                        fechaFinal = "2026-07-24 00:28:00"
                    )
                ),
                filteredTickets = listOf(
                    TicketDto(
                        id = 14,
                        nombreCliente = "Jaime Daniel Pedroza Contador",
                        direccionCliente = "Calle Isabel la Catolica #6A",
                        nombrePlan = "PLAN PREMIUM 200 MEGAS",
                        prioridad = "resuelto",
                        fechaFinal = "2026-07-24 00:28:00"
                    )
                )
            )
        )
    }
}
