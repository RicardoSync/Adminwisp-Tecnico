package softwarescobedo.com.mx.app_tecnico.data

import com.google.gson.Gson
import com.google.gson.JsonObject
import softwarescobedo.com.mx.app_tecnico.data.remote.ApiUrlBuilder
import softwarescobedo.com.mx.app_tecnico.data.remote.NetworkClient
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ComunidadesResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.CrearContratoRequestDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.CrearContratoResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.PaquetesResponseDto
import softwarescobedo.com.mx.app_tecnico.data.remote.dto.ServiciosExtraResponseDto

class ContractRepository {

    private val gson = Gson()

    /**
     * Consulta los paquetes consumiendo la API get_paquetes.php
     */
    suspend fun fetchPaquetes(
        baseUrl: String,
        subdominio: String,
        token: String,
        idUsuario: String
    ): Result<PaquetesResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildPaquetesUrl(
                baseUrl = baseUrl,
                subdominio = subdominio,
                token = token,
                idUsuario = idUsuario
            )

            val response = NetworkClient.apiService.getPaquetes(fullUrl)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: body.message ?: "Error al obtener paquetes."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.message())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Consulta las comunidades consumiendo la API get_comunidad.php
     */
    suspend fun fetchComunidades(
        baseUrl: String,
        subdominio: String,
        token: String,
        idUsuario: String
    ): Result<ComunidadesResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildComunidadUrl(
                baseUrl = baseUrl,
                subdominio = subdominio,
                token = token,
                idUsuario = idUsuario
            )

            val response = NetworkClient.apiService.getComunidades(fullUrl)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: body.message ?: "Error al obtener comunidades."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.message())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Consulta los servicios extra consumiendo la API get_servicios_extra.php
     */
    suspend fun fetchServiciosExtra(
        baseUrl: String,
        subdominio: String,
        token: String,
        idUsuario: String
    ): Result<ServiciosExtraResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildServiciosExtraUrl(
                baseUrl = baseUrl,
                subdominio = subdominio,
                token = token,
                idUsuario = idUsuario
            )

            val response = NetworkClient.apiService.getServiciosExtra(fullUrl)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: body.message ?: "Error al obtener servicios extra."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.message())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Envía la solicitud para registrar un nuevo contrato llamando a crear_contrato.php
     */
    suspend fun crearContrato(
        baseUrl: String,
        request: CrearContratoRequestDto
    ): Result<CrearContratoResponseDto> {
        return try {
            val fullUrl = ApiUrlBuilder.buildCrearContratoUrl(baseUrl)

            val response = NetworkClient.apiService.crearContrato(fullUrl, request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.error ?: body.message ?: "Error al crear el contrato."))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.message())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Parsea el cuerpo de error JSON devuelto por el servidor cuando la respuesta no es 2xx.
     */
    private fun parseErrorMessage(errorBodyString: String?, defaultMessage: String): String {
        if (errorBodyString.isNullOrBlank()) {
            return defaultMessage.ifBlank { "Error de comunicación con el servidor." }
        }
        return try {
            val jsonObject = gson.fromJson(errorBodyString, JsonObject::class.java)
            when {
                jsonObject.has("error") && !jsonObject.get("error").isJsonNull -> jsonObject.get("error").asString
                jsonObject.has("message") && !jsonObject.get("message").isJsonNull -> jsonObject.get("message").asString
                else -> defaultMessage.ifBlank { errorBodyString }
            }
        } catch (e: Exception) {
            errorBodyString.ifBlank { defaultMessage }
        }
    }
}
