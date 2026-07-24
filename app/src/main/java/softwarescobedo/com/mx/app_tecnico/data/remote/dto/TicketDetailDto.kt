package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO con el detalle completo del ticket y cliente asociado.
 */
data class TicketDetailDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("id_cliente")
    val idCliente: Int? = null,

    @SerializedName("cliente")
    val cliente: ClienteDto? = null,

    @SerializedName("id_tecnico")
    val idTecnico: Int? = null,

    @SerializedName("nombre_tecnico")
    val nombreTecnico: String? = null,

    @SerializedName("id_usuario_registro")
    val idUsuarioRegistro: Int? = null,

    @SerializedName("nombre_usuario_registro")
    val nombreUsuarioRegistro: String? = null,

    @SerializedName("fecha_inicio")
    val fechaInicio: String? = null,

    @SerializedName("fecha_final")
    val fechaFinal: String? = null,

    @SerializedName("descripcion")
    val descripcion: String? = null,

    @SerializedName("prioridad")
    val prioridad: String? = null,

    @SerializedName("evidencias")
    val evidencias: List<String>? = emptyList()
)
