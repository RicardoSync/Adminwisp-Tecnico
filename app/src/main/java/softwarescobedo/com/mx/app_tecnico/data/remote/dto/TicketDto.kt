package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO para la entidad Ticket devuelta por la API de WISP.
 */
data class TicketDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("id_cliente")
    val idCliente: Int? = null,

    @SerializedName("nombre_cliente")
    val nombreCliente: String? = null,

    @SerializedName("dni_rfc_cliente")
    val dniRfcCliente: String? = null,

    @SerializedName("telefono_cliente")
    val telefonoCliente: String? = null,

    @SerializedName("direccion_cliente")
    val direccionCliente: String? = null,

    @SerializedName("ip_cliente")
    val ipCliente: String? = null,

    @SerializedName("estado_cliente")
    val estadoCliente: Int? = null,

    @SerializedName("proximo_pago_cliente")
    val proximoPagoCliente: String? = null,

    @SerializedName("nombre_plan")
    val nombrePlan: String? = null,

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
    val prioridad: String? = null, // "resuelto", "emergencia", "prioridad", "normal"

    @SerializedName("evidencias")
    val evidencias: List<String>? = emptyList()
)
