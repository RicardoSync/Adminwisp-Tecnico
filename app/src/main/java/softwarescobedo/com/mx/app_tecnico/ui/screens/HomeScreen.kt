package softwarescobedo.com.mx.app_tecnico.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import softwarescobedo.com.mx.app_tecnico.ui.home.HomeUiState
import softwarescobedo.com.mx.app_tecnico.ui.home.HomeViewModel
import softwarescobedo.com.mx.app_tecnico.ui.theme.App_TecnicoTheme

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(),
    onNavigateToAjustes: () -> Unit
) {
    val state by homeViewModel.uiState.collectAsState()

    HomeMetricsContent(
        state = state,
        onRefresh = { homeViewModel.refreshMetrics() },
        onNavigateToAjustes = onNavigateToAjustes
    )
}

@Composable
fun HomeMetricsContent(
    state: HomeUiState,
    onRefresh: () -> Unit = {},
    onNavigateToAjustes: () -> Unit = {}
) {
    val settings = state.currentSettings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // --- ENCABEZADO TÉCNICO WISP Y BOTÓN REFRESCAR ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (settings.idUsuario.isNotBlank()) "ID Técnico: ${settings.idUsuario}" else "Técnico WISP",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = if (settings.subdominio.isNotBlank()) "Subdominio: ${settings.subdominio}" else "Servidor no configurado",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                    if (state.lastUpdated != null) {
                        Text(
                            text = "Última actualización: ${state.lastUpdated}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                        )
                    }
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar métricas",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // --- AVISO DE ERROR O CREDENCIALES FALTANTES ---
        if (state.errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Error al consultar API de tickets",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = onNavigateToAjustes) {
                        Text("Ajustes")
                    }
                }
            }
        }

        // --- DASHBOARD DE MÉTRICAS ---
        Text(
            text = "Dashboard de Métricas WISP",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // TARJETA PRINCIPAL: TOTAL DE TICKETS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL DE TICKETS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${state.totalTickets}",
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Text(
                    text = "${state.pendientesCount} tickets pendientes de atención",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                )
            }
        }

        // REJILLA DE TARJETAS DE MÉTRICAS (2x2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // METRICA 1: RESUELTOS
            MetricStatCard(
                title = "Resueltos",
                count = state.resueltosCount,
                percentage = state.resueltosPct,
                icon = Icons.Default.CheckCircle,
                badgeColor = Color(0xFF2E7D32),
                containerColor = Color(0xFFE8F5E9),
                contentColor = Color(0xFF1B5E20),
                modifier = Modifier.weight(1f)
            )

            // METRICA 2: EMERGENCIA
            MetricStatCard(
                title = "Emergencia",
                count = state.emergenciaCount,
                percentage = state.emergenciaPct,
                icon = Icons.Default.Error,
                badgeColor = Color(0xFFC62828),
                containerColor = Color(0xFFFFEBEE),
                contentColor = Color(0xFFB71C1C),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // METRICA 3: PRIORIDAD ALTA
            MetricStatCard(
                title = "Prioridad Alta",
                count = state.prioridadCount,
                percentage = state.prioridadPct,
                icon = Icons.Default.Warning,
                badgeColor = Color(0xFFEF6C00),
                containerColor = Color(0xFFFFF3E0),
                contentColor = Color(0xFFE65100),
                modifier = Modifier.weight(1f)
            )

            // METRICA 4: NORMAL
            MetricStatCard(
                title = "Normal",
                count = state.normalCount,
                percentage = state.normalPct,
                icon = Icons.Default.Info,
                badgeColor = Color(0xFF1565C0),
                containerColor = Color(0xFFE3F2FD),
                contentColor = Color(0xFF0D47A1),
                modifier = Modifier.weight(1f)
            )
        }

        // --- BARRA DE DISTRIBUCIÓN PORCENTUAL ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Distribución por Prioridad",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                // Barra gráfica proporcional
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (state.resueltosPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(state.resueltosPct.coerceAtLeast(0.1f))
                                .fillMaxHeight()
                                .background(Color(0xFF2E7D32))
                        )
                    }
                    if (state.emergenciaPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(state.emergenciaPct.coerceAtLeast(0.1f))
                                .fillMaxHeight()
                                .background(Color(0xFFC62828))
                        )
                    }
                    if (state.prioridadPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(state.prioridadPct.coerceAtLeast(0.1f))
                                .fillMaxHeight()
                                .background(Color(0xFFEF6C00))
                        )
                    }
                    if (state.normalPct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(state.normalPct.coerceAtLeast(0.1f))
                                .fillMaxHeight()
                                .background(Color(0xFF1565C0))
                        )
                    }
                }

                // Leyendas
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LegendRow(label = "Resueltos", value = "${state.resueltosCount} (${String.format("%.1f", state.resueltosPct)}%)", color = Color(0xFF2E7D32))
                    LegendRow(label = "Emergencia", value = "${state.emergenciaCount} (${String.format("%.1f", state.emergenciaPct)}%)", color = Color(0xFFC62828))
                    LegendRow(label = "Prioridad Alta", value = "${state.prioridadCount} (${String.format("%.1f", state.prioridadPct)}%)", color = Color(0xFFEF6C00))
                    LegendRow(label = "Normal", value = "${state.normalCount} (${String.format("%.1f", state.normalPct)}%)", color = Color(0xFF1565C0))
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    title: String,
    count: Int,
    percentage: Float,
    icon: ImageVector,
    badgeColor: Color,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(24.dp)
                )

                Surface(
                    color = badgeColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${String.format("%.0f", percentage)}%",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }

            Text(
                text = "$count",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun LegendRow(
    label: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    App_TecnicoTheme {
        HomeMetricsContent(
            state = HomeUiState(
                totalTickets = 9,
                resueltosCount = 3,
                emergenciaCount = 1,
                prioridadCount = 4,
                normalCount = 1,
                pendientesCount = 6,
                resueltosPct = 33.3f,
                emergenciaPct = 11.1f,
                prioridadPct = 44.4f,
                normalPct = 11.1f,
                lastUpdated = "12:45:00"
            )
        )
    }
}
