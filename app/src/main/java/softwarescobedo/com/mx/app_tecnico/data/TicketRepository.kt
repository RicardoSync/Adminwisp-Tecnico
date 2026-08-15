package softwarescobedo.com.mx.app_tecnico.data

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import softwarescobedo.com.mx.app_tecnico.data.remote.ApiUrlBuilder
import softwarescobedo.com.mx.app_tecnico.data.remote.NetworkClient
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ResolveTicketResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketDetailResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.TicketsResponseDto

class TicketRepository {

    /**
     * Consulta los tickets consumiendo la API de forma dinámica utilizando la configuración
     * guardada en el dispositivo.
     */
    suspend fun fetchTickets(
        baseUrl: String,
        subdominio: String,
        token: String,
        idTecnico: String
    ): Result<TicketsResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildTicketsUrl(
                baseUrl = baseUrl,
                subdominio = subdominio,
                token = token,
                idTecnico = idTecnico
            )

            val response = NetworkClient.apiService.getTickets(fullUrl)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error en servidor (${response.code()}): ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene la información detallada de un ticket específico mediante la API dinámica.
     */
    suspend fun fetchTicketDetail(
        baseUrl: String,
        subdominio: String,
        token: String,
        idTecnico: String,
        idTicket: Int
    ): Result<TicketDetailResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildTicketDetailUrl(
                baseUrl = baseUrl,
                subdominio = subdominio,
                token = token,
                idTecnico = idTecnico,
                idTicket = idTicket
            )

            val response = NetworkClient.apiService.getTicketDetail(fullUrl)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener detalle del ticket #${idTicket} (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envía la resolución de un ticket mediante la API POST multipart/form-data.
     */
    suspend fun resolveTicket(
        baseUrl: String,
        subdominio: String,
        token: String,
        idTecnico: String,
        idTicket: Int,
        descripcion: String,
        imageUris: List<Uri>,
        context: Context
    ): Result<ResolveTicketResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildResolveTicketUrl(baseUrl)

            val textMediaType = "text/plain".toMediaTypeOrNull()
            val tokenPart = token.toRequestBody(textMediaType)
            val subdominioPart = subdominio.toRequestBody(textMediaType)
            val idTecnicoPart = idTecnico.toRequestBody(textMediaType)
            val idTicketPart = idTicket.toString().toRequestBody(textMediaType)
            val descripcionPart = descripcion.toRequestBody(textMediaType)

            val evidenciasParts = mutableListOf<MultipartBody.Part>()
            imageUris.forEach { uri ->
                val part = uriToMultipartBodyPart(uri, context, "evidencias[]")
                if (part != null) {
                    evidenciasParts.add(part)
                }
            }

            val response = NetworkClient.apiService.resolveTicket(
                fullUrl = fullUrl,
                token = tokenPart,
                subdominio = subdominioPart,
                idTecnico = idTecnicoPart,
                idTicket = idTicketPart,
                descripcion = descripcionPart,
                evidencias = evidenciasParts
            )

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.message ?: "No se pudo resolver el ticket."))
                }
            } else {
                Result.failure(Exception("Error en servidor al resolver ticket (${response.code()}): ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun uriToMultipartBodyPart(uri: Uri, context: Context, partName: String): MultipartBody.Part? {
        return try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val bytes = inputStream.readBytes()
            inputStream.close()

            val rawMimeType = contentResolver.getType(uri) ?: "image/jpeg"
            val mimeType = if (rawMimeType.equals("image/jpg", ignoreCase = true)) {
                "image/jpeg"
            } else {
                rawMimeType
            }

            val requestFile = bytes.toRequestBody(mimeType.toMediaTypeOrNull())

            val extension = when {
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpeg"
            }

            val filename = "evidencia_${System.currentTimeMillis()}.$extension"
            MultipartBody.Part.createFormData(partName, filename, requestFile)
        } catch (e: Exception) {
            null
        }
    }
}
