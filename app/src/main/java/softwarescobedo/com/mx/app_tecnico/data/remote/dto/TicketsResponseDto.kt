package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO para la respuesta raíz de la API de tickets.
 */
data class TicketsResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("subdominio")
    val subdominio: String? = null,

    @SerializedName("total")
    val total: Int? = null,

    @SerializedName("data")
    val data: List<TicketDto>? = emptyList(),

    @SerializedName("message")
    val message: String? = null
)
