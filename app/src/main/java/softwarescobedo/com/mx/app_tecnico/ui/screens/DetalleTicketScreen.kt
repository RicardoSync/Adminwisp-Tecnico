package softwarescobedo.com.mx.app_tecnico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import softwarescobedo.com.mx.app_tecnico.data.remote.ApiUrlBuilder
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ClienteDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketDetailDto
import softwarescobedo.com.mx.app_tecnico.ui.components.ClientLocationMapCard
import softwarescobedo.com.mx.app_tecnico.ui.detalle.DetalleTicketUiState
import softwarescobedo.com.mx.app_tecnico.ui.detalle.DetalleTicketViewModel
import softwarescobedo.com.mx.app_tecnico.ui.theme.App_TecnicoTheme

@Composable
fun DetalleTicketScreen(
    ticketId: Int,
    viewModel: DetalleTicketViewModel = viewModel(),
    onNavigateToAjustes: () -> Unit = {},
    onNavigateToResolver: (ticketId: Int) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(ticketId) {
        viewModel.loadTicketDetail(ticketId)
    }

    DetalleTicketContent(
        ticketId = ticketId,
        state = state,
        onRefresh = { viewModel.loadTicketDetail(ticketId) },
        onNavigateToAjustes = onNavigateToAjustes,
        onNavigateToResolver = onNavigateToResolver
    )
}

@Composable
fun DetalleTicketContent(
    ticketId: Int,
    state: DetalleTicketUiState,
    onRefresh: () -> Unit = {},
    onNavigateToAjustes: () -> Unit = {},
    onNavigateToResolver: (ticketId: Int) -> Unit = {}
) {
    // Estado para mostrar imagen en pantalla completa
    var fullScreenImageUrl by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // --- CARGANDO / ERROR ---
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cargando detalle del ticket #$ticketId...")
                }
            }
        } else if (state.errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Error al obtener detalle",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Text(text = state.errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onRefresh) { Text("Reintentar") }
                        OutlinedButton(onClick = onNavigateToAjustes) { Text("Ajustes") }
                    }
                }
            }
        } else if (state.ticketDetail != null) {
            val ticket = state.ticketDetail
            val cliente = ticket.cliente

            // TARJETA 1: DATOS GENERALES DEL TICKET
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ticket #${ticket.id}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        PrioridadBadge(prioridad = ticket.prioridad ?: "normal")
                    }

                    HorizontalDivider()

                    // Descripción
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(20.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Descripción de la Falla:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = ticket.descripcion?.ifEmpty { "Sin descripción" } ?: "Sin descripción",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    // Fecha Inicio / Final
                    DetailRow(icon = Icons.Default.CalendarMonth, label = "Fecha Inicio", value = ticket.fechaInicio ?: "-")
                    ticket.fechaFinal?.takeIf { it.isNotBlank() }?.let { fecha ->
                        DetailRow(icon = Icons.Default.CheckCircle, label = "Fecha Resolución", value = fecha)
                    }

                    // Técnico asignado
                    DetailRow(icon = Icons.Default.Person, label = "Técnico Asignado", value = ticket.nombreTecnico ?: "ID ${ticket.idTecnico}")
                }
            }

            // TARJETA 2: INFORMACIÓN DEL CLIENTE WISP
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Datos del Cliente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    DetailRow(icon = Icons.Default.Person, label = "Cliente", value = cliente?.nombreCompleto ?: "Cliente ID ${ticket.idCliente}")
                    DetailRow(icon = Icons.Default.Phone, label = "Teléfono", value = cliente?.telefono?.ifEmpty { "No registrado" } ?: "No registrado")
                    DetailRow(icon = Icons.Default.LocationOn, label = "Dirección", value = cliente?.direccion?.ifEmpty { "Sin dirección especificada" } ?: "Sin dirección especificada")
                    DetailRow(icon = Icons.Default.Router, label = "IP Cliente", value = cliente?.ipCliente?.ifEmpty { "Sin IP estática" } ?: "Sin IP estática")

                    if (cliente?.nombrePlan != null) {
                        DetailRow(
                            icon = Icons.Default.Speed,
                            label = "Plan Contratado",
                            value = "${cliente.nombrePlan} (${cliente.velocidadBajada ?: "-"} / ${cliente.velocidadSubida ?: "-"})"
                        )
                    }
                }
            }

            // TARJETA 3: MAPA INTERACTIVO Y NAVEGACIÓN A GOOGLE MAPS
            ClientLocationMapCard(cliente = cliente)

            // SECCIÓN DE EVIDENCIAS (IMÁGENES Y ARCHIVOS ADJUNTOS)
            if (!ticket.evidencias.isNullOrEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Evidencias del Ticket (${ticket.evidencias.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider()

                        ticket.evidencias.forEachIndexed { index, evidenciaPath ->
                            val fullEvidenceUrl = ApiUrlBuilder.buildEvidenceUrl(
                                baseUrl = state.settings.urlBase,
                                subdominio = state.settings.subdominio,
                                evidencePath = evidenciaPath
                            )

                            val isImage = evidenciaPath.endsWith(".png", ignoreCase = true) ||
                                          evidenciaPath.endsWith(".jpg", ignoreCase = true) ||
                                          evidenciaPath.endsWith(".jpeg", ignoreCase = true) ||
                                          evidenciaPath.endsWith(".webp", ignoreCase = true) ||
                                          evidenciaPath.endsWith(".gif", ignoreCase = true)

                            if (isImage) {
                                // TARJETA DE IMAGEN DE EVIDENCIA CON COIL (AMPLIABLE AL TOCAR)
                                Card(
                                    onClick = { fullScreenImageUrl = fullEvidenceUrl },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Imagen #${index + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "(Toca para ampliar)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 180.dp, max = 280.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.surface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = fullEvidenceUrl,
                                                contentDescription = "Evidencia #${index + 1}",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Fit
                                            )
                                        }

                                        Text(
                                            text = fullEvidenceUrl,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                // TARJETA DE ARCHIVO ADJUNTO (NO IMAGEN)
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.InsertDriveFile,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = evidenciaPath.substringAfterLast("/"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = fullEvidenceUrl,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val isResuelto = ticket.prioridad?.lowercase() == "resuelto" || !ticket.fechaFinal.isNullOrBlank()

            Button(
                onClick = { onNavigateToResolver(ticket.id) },
                enabled = !isResuelto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = Color(0xFFC8E6C9),
                    disabledContentColor = Color(0xFF1B5E20)
                )
            ) {
                Icon(
                    imageVector = if (isResuelto) Icons.Default.CheckCircle else Icons.Default.Build,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isResuelto) "Ticket Resuelto" else "Resolver Ticket",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // --- MODAL DE IMAGEN A PANTALLA COMPLETA AL HACER CLIC ---
    if (fullScreenImageUrl != null) {
        Dialog(
            onDismissRequest = { fullScreenImageUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { fullScreenImageUrl = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = fullScreenImageUrl,
                    contentDescription = "Imagen a pantalla completa",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { fullScreenImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar imagen",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun PrioridadBadge(prioridad: String) {
    val p = prioridad.lowercase()
    val (bgColor, textColor, label) = when {
        p == "resuelto" -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Resuelto")
        p == "emergencia" -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), "Emergencia")
        p == "prioridad" -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Prioridad Alta")
        else -> Triple(Color(0xFFE3F2FD), Color(0xFF0D47A1), "Normal")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleTicketScreenPreview() {
    App_TecnicoTheme {
        DetalleTicketContent(
            ticketId = 13,
            state = DetalleTicketUiState(
                ticketDetail = TicketDetailDto(
                    id = 13,
                    idCliente = 30,
                    cliente = ClienteDto(
                        id = 30,
                        nombreCompleto = "Julio",
                        telefono = "6363748573",
                        direccion = "Av. Principal #100",
                        ipCliente = "565.67.567.76",
                        nombrePlan = "Plan de 10MG",
                        velocidadBajada = "10M",
                        velocidadSubida = "10M"
                    ),
                    idTecnico = 5,
                    nombreTecnico = "admin2",
                    fechaInicio = "2026-07-23 15:24:10",
                    descripcion = "Equipo quemado por corte eléctrico",
                    prioridad = "normal",
                    evidencias = listOf("assets/uploads/tickets/ticket_ext_6a630630804ee9.73444473.png")
                )
            )
        )
    }
}
