package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CrearContratoRequestDto(
    @SerializedName("token")
    val token: String,

    @SerializedName("subdominio")
    val subdominio: String,

    @SerializedName("id_usuario")
    val idUsuario: Int,

    @SerializedName("nombre_completo")
    val nombreCompleto: String,

    @SerializedName("telefono")
    val telefono: String,

    @SerializedName("direccion")
    val direccion: String,

    @SerializedName("id_paquete")
    val idPaquete: Int,

    @SerializedName("id_comunidad")
    val idComunidad: Int? = null,

    @SerializedName("dni_rfc")
    val dniRfc: String? = null,

    @SerializedName("telefono_secundario")
    val telefonoSecundario: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("coordenadas")
    val coordenadas: String? = null,

    @SerializedName("id_servicio_extra")
    val idServicioExtra: Int? = null,

    @SerializedName("costo_instalacion")
    val costoInstalacion: Double? = 0.0,

    @SerializedName("dia_corte")
    val diaCorte: Int? = 25,

    @SerializedName("fecha_contrato")
    val fechaContrato: String? = null,

    @SerializedName("fecha_instalacion_programada")
    val fechaInstalacionProgramada: String? = null,

    @SerializedName("observaciones")
    val observaciones: String? = null
)

data class CrearContratoResponseDto(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null,

    @SerializedName("data")
    val data: ContratoCreadoDataDto? = null
)

data class ContratoCreadoDataDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("folio")
    val folio: String? = null,

    @SerializedName("nombre_completo")
    val nombreCompleto: String? = null,

    @SerializedName("dni_rfc")
    val dniRfc: String? = null,

    @SerializedName("telefono")
    val telefono: String? = null,

    @SerializedName("telefono_secundario")
    val telefonoSecundario: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("direccion")
    val direccion: String? = null,

    @SerializedName("id_comunidad")
    val idComunidad: Int? = null,

    @SerializedName("coordenadas")
    val coordenadas: String? = null,

    @SerializedName("id_paquete")
    val idPaquete: Int? = null,

    @SerializedName("nombre_paquete")
    val nombrePaquete: String? = null,

    @SerializedName("precio_paquete")
    val precioPaquete: Double? = null,

    @SerializedName("id_servicio_extra")
    val idServicioExtra: Int? = null,

    @SerializedName("costo_instalacion")
    val costoInstalacion: String? = null,

    @SerializedName("dia_corte")
    val diaCorte: Int? = null,

    @SerializedName("fecha_contrato")
    val fechaContrato: String? = null,

    @SerializedName("fecha_instalacion_programada")
    val fechaInstalacionProgramada: String? = null,

    @SerializedName("observaciones")
    val observaciones: String? = null,

    @SerializedName("estado")
    val estado: String? = null,

    @SerializedName("id_usuario_registro")
    val idUsuarioRegistro: Int? = null
)
