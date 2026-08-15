package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ComunidadesResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("subdominio")
    val subdominio: String? = null,

    @SerializedName("total")
    val total: Int? = null,

    @SerializedName("data")
    val data: List<ComunidadDto>? = emptyList(),

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null
)

data class ComunidadDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String? = null,

    @SerializedName("total_paquetes")
    val totalPaquetes: Int? = null,

    @SerializedName("paquetes")
    val paquetes: List<PaqueteDto>? = emptyList()
)
