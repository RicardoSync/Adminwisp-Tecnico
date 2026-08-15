package softwarescobedo.com.mx.app_tecnico.data.remote

object ApiUrlBuilder {

    /**
     * Formatea la URL base para asegurar prefijo http/https y barra diagonal final.
     */
    private fun formatBaseUrl(baseUrl: String): String {
        val cleanBase = baseUrl.trim().replace("\\s+".toRegex(), "")
        var formattedBase = when {
            cleanBase.isEmpty() -> "https://miwispro.net/"
            cleanBase.startsWith("http://", ignoreCase = true) || 
            cleanBase.startsWith("https://", ignoreCase = true) -> cleanBase
            else -> "https://$cleanBase"
        }

        if (!formattedBase.endsWith("/")) {
            formattedBase += "/"
        }
        return formattedBase
    }

    /**
     * Construye la URL completa dinámicamente para obtener los tickets del técnico.
     */
    fun buildTicketsUrl(
        baseUrl: String,
        subdominio: String,
        token: String,
        idTecnico: String
    ): String {
        val formattedBase = formatBaseUrl(baseUrl)
        val cleanSub = subdominio.trim().replace("\\s+".toRegex(), "")
        val cleanTok = token.trim().replace("\\s+".toRegex(), "")
        val cleanTec = idTecnico.trim().replace("\\s+".toRegex(), "")

        return "${formattedBase}api/app_tecnico_tickets.php?token=$cleanTok&subdominio=$cleanSub&id_tecnico=$cleanTec"
    }

    /**
     * Construye la URL completa dinámicamente para ver el detalle de un ticket específico.
     * Ejemplo: https://miwispro.net/api/app_tecnico_ver_ticket.php?token=...&subdominio=...&id_tecnico=5&id_ticket=13
     */
    fun buildTicketDetailUrl(
        baseUrl: String,
        subdominio: String,
        token: String,
        idTecnico: String,
        idTicket: Int
    ): String {
        val formattedBase = formatBaseUrl(baseUrl)
        val cleanSub = subdominio.trim().replace("\\s+".toRegex(), "")
        val cleanTok = token.trim().replace("\\s+".toRegex(), "")
        val cleanTec = idTecnico.trim().replace("\\s+".toRegex(), "")

        return "${formattedBase}api/app_tecnico_ver_ticket.php?token=$cleanTok&subdominio=$cleanSub&id_tecnico=$cleanTec&id_ticket=$idTicket"
    }

    /**
     * Construye la URL para resolver un ticket mediante POST multipart.
     * Ejemplo: https://miwispro.net/api/app_tecnico_resolver_ticket.php
     */
    fun buildResolveTicketUrl(baseUrl: String): String {
        val formattedBase = formatBaseUrl(baseUrl)
        return "${formattedBase}api/app_tecnico_resolver_ticket.php"
    }

    /**
     * Construye la URL para obtener la lista de paquetes.
     * Ejemplo: https://{urlbase}/api/get_paquetes.php?token={token}&subdominio={subdominio}&id_usuario={id}
     */
    fun buildPaquetesUrl(
        baseUrl: String,
        subdominio: String,
        token: String,
        idUsuario: String
    ): String {
        val formattedBase = formatBaseUrl(baseUrl)
        val cleanSub = subdominio.trim().replace("\\s+".toRegex(), "")
        val cleanTok = token.trim().replace("\\s+".toRegex(), "")
        val cleanUser = idUsuario.trim().replace("\\s+".toRegex(), "")

        return "${formattedBase}api/get_paquetes.php?token=$cleanTok&subdominio=$cleanSub&id_usuario=$cleanUser"
    }

    /**
     * Construye la URL para obtener la lista de comunidades.
     * Ejemplo: https://{urlbase}/api/get_comunidad.php?token={token}&subdominio={subdominio}&id_usuario={id}
     */
    fun buildComunidadUrl(
        baseUrl: String,
        subdominio: String,
        token: String,
        idUsuario: String
    ): String {
        val formattedBase = formatBaseUrl(baseUrl)
        val cleanSub = subdominio.trim().replace("\\s+".toRegex(), "")
        val cleanTok = token.trim().replace("\\s+".toRegex(), "")
        val cleanUser = idUsuario.trim().replace("\\s+".toRegex(), "")

        return "${formattedBase}api/get_comunidad.php?token=$cleanTok&subdominio=$cleanSub&id_usuario=$cleanUser"
    }

    /**
     * Construye la URL para obtener la lista de servicios extra.
     * Ejemplo: https://{urlbase}/api/get_servicios_extra.php?token={token}&subdominio={subdominio}&id_usuario={id}
     */
    fun buildServiciosExtraUrl(
        baseUrl: String,
        subdominio: String,
        token: String,
        idUsuario: String
    ): String {
        val formattedBase = formatBaseUrl(baseUrl)
        val cleanSub = subdominio.trim().replace("\\s+".toRegex(), "")
        val cleanTok = token.trim().replace("\\s+".toRegex(), "")
        val cleanUser = idUsuario.trim().replace("\\s+".toRegex(), "")

        return "${formattedBase}api/get_servicios_extra.php?token=$cleanTok&subdominio=$cleanSub&id_usuario=$cleanUser"
    }

    /**
     * Construye la URL para crear un contrato.
     * Ejemplo: https://{urlbase}/api/crear_contrato.php
     */
    fun buildCrearContratoUrl(baseUrl: String): String {
        val formattedBase = formatBaseUrl(baseUrl)
        return "${formattedBase}api/crear_contrato.php"
    }

    /**
     * Construye la URL completa de una imagen o archivo de evidencia adjunto a un ticket.
     * Ejemplo: https://demo.miwispro.net/assets/uploads/tickets/ticket_ext_6a630630804ee9.73444473.png
     */
    fun buildEvidenceUrl(
        baseUrl: String,
        subdominio: String,
        evidencePath: String
    ): String {
        val path = evidencePath.trim().removePrefix("/")
        val cleanSub = subdominio.trim().replace("\\s+".toRegex(), "").lowercase()

        // Si la ruta ya es una URL absoluta (http:// o https://)
        if (path.startsWith("http://", ignoreCase = true) || path.startsWith("https://", ignoreCase = true)) {
            return path
        }

        val rawBase = formatBaseUrl(baseUrl)
        val scheme = if (rawBase.startsWith("http://", ignoreCase = true)) "http://" else "https://"
        var host = rawBase.removePrefix("https://").removePrefix("http://").removeSuffix("/")

        // Si el subdominio no está vacío y el host no comienza aún con el subdominio (y no es una IP numérica)
        if (cleanSub.isNotEmpty() && !host.startsWith("$cleanSub.", ignoreCase = true) && !host.matches("^\\d+\\.\\d+\\.\\d+\\.\\d+.*".toRegex())) {
            host = "$cleanSub.$host"
        }

        return "$scheme$host/$path"
    }
}
