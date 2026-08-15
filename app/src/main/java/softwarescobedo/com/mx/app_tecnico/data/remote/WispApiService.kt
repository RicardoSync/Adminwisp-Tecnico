package softwarescobedo.com.mx.app_tecnico.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Url
import retrofit2.http.Body
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ComunidadesResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.CrearContratoRequestDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.CrearContratoResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.PaquetesResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ResolveTicketResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketDetailResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketsResponseDto

import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ServiciosExtraResponseDto

interface WispApiService {

    /**
     * Petición GET a la API de lista de tickets con URL completa dinámica.
     */
    @GET
    suspend fun getTickets(
        @Url fullUrl: String
    ): Response<TicketsResponseDto>

    /**
     * Petición GET a la API de detalle de ticket con URL completa dinámica.
     */
    @GET
    suspend fun getTicketDetail(
        @Url fullUrl: String
    ): Response<TicketDetailResponseDto>

    /**
     * Petición POST (multipart/form-data) para resolver un ticket con solución técnica e imágenes de evidencias.
     */
    @Multipart
    @POST
    suspend fun resolveTicket(
        @Url fullUrl: String,
        @Part("token") token: RequestBody,
        @Part("subdominio") subdominio: RequestBody,
        @Part("id_tecnico") idTecnico: RequestBody,
        @Part("id_ticket") idTicket: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part evidencias: List<MultipartBody.Part>
    ): Response<ResolveTicketResponseDto>

    /**
     * Petición GET a la API de obtener paquetes.
     */
    @GET
    suspend fun getPaquetes(
        @Url fullUrl: String
    ): Response<PaquetesResponseDto>

    /**
     * Petición GET a la API de obtener comunidades.
     */
    @GET
    suspend fun getComunidades(
        @Url fullUrl: String
    ): Response<ComunidadesResponseDto>

    /**
     * Petición GET a la API de obtener servicios extra.
     */
    @GET
    suspend fun getServiciosExtra(
        @Url fullUrl: String
    ): Response<ServiciosExtraResponseDto>

    /**
     * Petición POST JSON a la API para registrar un nuevo contrato.
     */
    @POST
    suspend fun crearContrato(
        @Url fullUrl: String,
        @Body request: CrearContratoRequestDto
    ): Response<CrearContratoResponseDto>
}
