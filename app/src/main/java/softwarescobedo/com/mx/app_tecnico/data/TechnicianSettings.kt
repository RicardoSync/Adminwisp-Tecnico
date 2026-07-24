package softwarescobedo.com.mx.app_tecnico.data

/**
 * Modelo de datos para las configuraciones del técnico WISP.
 * Contiene los 4 campos requeridos para la conexión y autenticación local.
 */
data class TechnicianSettings(
    val urlBase: String = "https://miwispro.net/",
    val subdominio: String = "demo",
    val token: String = "apiToken12",
    val idUsuario: String = "23"
)
