package softwarescobedo.com.mx.app_tecnico.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO para la información del cliente del ticket WISP.
 */
data class ClienteDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre_completo")
    val nombreCompleto: String? = null,

    @SerializedName("dni_rfc")
    val dniRfc: String? = null,

    @SerializedName("telefono")
    val telefono: String? = null,

    @SerializedName("direccion")
    val direccion: String? = null,

    @SerializedName("ip_cliente")
    val ipCliente: String? = null,

    @SerializedName("estado")
    val estado: Int? = null,

    @SerializedName("proximo_pago")
    val proximoPago: String? = null,

    @SerializedName("dia_corte")
    val diaCorte: Int? = null,

    @SerializedName("id_comunidad")
    val idComunidad: Int? = null,

    @SerializedName("id_ap")
    val idAp: Int? = null,

    @SerializedName("nombre_plan")
    val nombrePlan: String? = null,

    @SerializedName("precio_plan")
    val precioPlan: String? = null,

    @SerializedName("velocidad_subida")
    val velocidadSubida: String? = null,

    @SerializedName("velocidad_bajada")
    val velocidadBajada: String? = null,

    @SerializedName("coordenadas")
    val coordenadas: String? = null,

    @SerializedName("latitud")
    val latitud: String? = null,

    @SerializedName("longitud")
    val longitud: String? = null,

    @SerializedName("lat")
    val lat: String? = null,

    @SerializedName("lng")
    val lng: String? = null
) {
    /**
     * Parsea y retorna las coordenadas (latitud, longitud) del cliente si existen.
     */
    fun getCoordinatesPair(): Pair<Double, Double>? {
        // 1. Intentar con latitud y longitud independientes
        val latVal = latitud?.toDoubleOrNull() ?: lat?.toDoubleOrNull()
        val lngVal = longitud?.toDoubleOrNull() ?: lng?.toDoubleOrNull()
        if (latVal != null && lngVal != null) {
            return Pair(latVal, lngVal)
        }

        // 2. Intentar parsear el string 'coordenadas' (ej. "21.88234, -102.28259")
        if (!coordenadas.isNullOrBlank()) {
            val parts = coordenadas.split(",", ";").map { it.trim() }
            if (parts.size >= 2) {
                val pLat = parts[0].toDoubleOrNull()
                val pLng = parts[1].toDoubleOrNull()
                if (pLat != null && pLng != null) {
                    return Pair(pLat, pLng)
                }
            }
        }

        // 3. Intentar buscar patrón de coordenadas en la dirección mediante Regex
        if (!direccion.isNullOrBlank()) {
            val regex = "(-?\\d+\\.\\d+)\\s*,\\s*(-?\\d+\\.\\d+)".toRegex()
            val match = regex.find(direccion)
            if (match != null && match.groupValues.size >= 3) {
                val rLat = match.groupValues[1].toDoubleOrNull()
                val rLng = match.groupValues[2].toDoubleOrNull()
                if (rLat != null && rLng != null) {
                    return Pair(rLat, rLng)
                }
            }
        }

        return null
    }
}
