package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO para la respuesta raíz del detalle del ticket (`app_tecnico_ver_ticket.php`).
 */
data class TicketDetailResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("subdominio")
    val subdominio: String? = null,

    @SerializedName("data")
    val data: TicketDetailDto? = null,

    @SerializedName("message")
    val message: String? = null
)
