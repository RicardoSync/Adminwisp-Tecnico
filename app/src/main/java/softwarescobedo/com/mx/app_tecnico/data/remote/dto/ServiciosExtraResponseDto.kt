package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ServiciosExtraResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("subdominio")
    val subdominio: String? = null,

    @SerializedName("total")
    val total: Int? = null,

    @SerializedName("data")
    val data: List<ServicioExtraDto>? = emptyList(),

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null
)

data class ServicioExtraDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String? = null,

    @SerializedName("descripcion")
    val descripcion: String? = null,

    @SerializedName("precio")
    val precio: Double? = null,

    @SerializedName("precio_formateado")
    val precioFormateado: String? = null
)
