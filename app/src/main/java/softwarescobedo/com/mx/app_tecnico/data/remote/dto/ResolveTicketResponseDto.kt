package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO para el objeto data retornado por `app_tecnico_resolver_ticket.php`.
 */
data class ResolveTicketDataDto(
    @SerializedName("id_ticket")
    val idTicket: Int? = null,

    @SerializedName("prioridad")
    val prioridad: String? = null,

    @SerializedName("fecha_solucion")
    val fechaSolucion: String? = null,

    @SerializedName("descripcion_actualizada")
    val descripcionActualizada: String? = null,

    @SerializedName("evidencias")
    val evidencias: List<String>? = emptyList()
)

/**
 * DTO para la respuesta raíz de la API de resolución de tickets.
 */
data class ResolveTicketResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("subdominio")
    val subdominio: String? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: ResolveTicketDataDto? = null
)
