package softwarescobedo.com.mx.app_tecnico.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.material.icons.filled.Description

/**
 * Definición de las pantallas principales para la navegación inferior (Bottom Navigation Bar)
 * y títulos superiores (TopTitle).
 */
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Inicio", Icons.Default.Home)
    object Lista : Screen("lista", "Lista de Tickets", Icons.Default.FormatListNumbered)
    object Contratos : Screen("contratos", "Contratos", Icons.Default.Description)
    object Ajustes : Screen("ajustes", "Ajustes del Sistema", Icons.Default.Settings)
    object DetalleTicket : Screen("detalle_ticket/{ticketId}", "Detalle de Ticket", Icons.Default.ConfirmationNumber) {
        fun createRoute(ticketId: Int) = "detalle_ticket/$ticketId"
    }
    object ResolverTicket : Screen("resolver_ticket/{ticketId}", "Resolver Ticket", Icons.Default.CheckCircle) {
        fun createRoute(ticketId: Int) = "resolver_ticket/$ticketId"
    }

    companion object {
        // Elementos visibles en la barra de navegación inferior
        val items = listOf(Home, Lista, Contratos, Ajustes)

        fun getTitleForRoute(routePattern: String?, ticketIdArg: Int? = null): String {
            if (routePattern == null) return Home.title
            return when {
                routePattern == Home.route -> Home.title
                routePattern == Lista.route -> Lista.title
                routePattern == Contratos.route -> "Crear Nuevo Contrato"
                routePattern == Ajustes.route -> Ajustes.title
                routePattern == DetalleTicket.route -> {
                    if (ticketIdArg != null && ticketIdArg > 0) "Detalle de Ticket #$ticketIdArg" else "Detalle de Ticket"
                }
                routePattern == ResolverTicket.route -> {
                    if (ticketIdArg != null && ticketIdArg > 0) "Resolver Ticket #$ticketIdArg" else "Resolver Ticket"
                }
                routePattern.startsWith("detalle_ticket/") -> {
                    val id = routePattern.substringAfter("detalle_ticket/")
                    "Detalle de Ticket #$id"
                }
                routePattern.startsWith("resolver_ticket/") -> {
                    val id = routePattern.substringAfter("resolver_ticket/")
                    "Resolver Ticket #$id"
                }
                else -> Home.title
            }
        }
    }
}
