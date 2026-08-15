package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PaquetesResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("subdominio")
    val subdominio: String? = null,

    @SerializedName("total")
    val total: Int? = null,

    @SerializedName("data")
    val data: List<PaqueteDto>? = emptyList(),

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null
)

data class PaqueteDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String? = null,

    @SerializedName("nombre_plan")
    val nombrePlan: String? = null,

    @SerializedName("precio")
    val precio: Double? = null,

    @SerializedName("precio_formateado")
    val precioFormateado: String? = null,

    @SerializedName("velocidad")
    val velocidad: String? = null,

    @SerializedName("velocidad_subida")
    val velocidadSubida: String? = null,

    @SerializedName("velocidad_bajada")
    val velocidadBajada: String? = null,

    @SerializedName("is_pppoe")
    val isPppoe: Int? = 0,

    @SerializedName("id_router")
    val idRouter: Int? = null
)
