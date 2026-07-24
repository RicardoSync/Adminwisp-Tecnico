package softwarescobedo.com.mx.app_tecnico.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Extensión para instanciar DataStore a nivel de Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "technician_settings")

class SettingsRepository(private val context: Context) {

    private object PreferencesKeys {
        val URL_BASE = stringPreferencesKey("url_base")
        val SUBDOMINIO = stringPreferencesKey("subdominio")
        val TOKEN = stringPreferencesKey("token")
        val ID_USUARIO = stringPreferencesKey("id_usuario")
    }

    /**
     * Lectura (READ) reactiva de los 4 campos guardados en DataStore
     */
    val settingsFlow: Flow<TechnicianSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val savedUrl = preferences[PreferencesKeys.URL_BASE]
            TechnicianSettings(
                urlBase = if (savedUrl.isNullOrBlank()) "https://miwispro.net/" else savedUrl,
                subdominio = preferences[PreferencesKeys.SUBDOMINIO] ?: "",
                token = preferences[PreferencesKeys.TOKEN] ?: "",
                idUsuario = preferences[PreferencesKeys.ID_USUARIO] ?: ""
            )
        }

    /**
     * Crear / Actualizar (CREATE / UPDATE) los 4 campos en almacenamiento local
     * Elimina TODOS los espacios (al inicio, al final o en medio) antes de guardar.
     */
    suspend fun saveSettings(settings: TechnicianSettings) {
        val cleanUrl = settings.urlBase.cleanAllSpaces()
        val cleanSubdominio = settings.subdominio.cleanAllSpaces()
        val cleanToken = settings.token.cleanAllSpaces()
        val cleanIdUsuario = settings.idUsuario.cleanAllSpaces()

        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.URL_BASE] = if (cleanUrl.isEmpty()) "https://miwispro.net/" else cleanUrl
            preferences[PreferencesKeys.SUBDOMINIO] = cleanSubdominio
            preferences[PreferencesKeys.TOKEN] = cleanToken
            preferences[PreferencesKeys.ID_USUARIO] = cleanIdUsuario
        }
    }

    /**
     * Eliminar (DELETE / CLEAR) la configuración almacenada localmente
     */
    suspend fun clearSettings() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    companion object {
        /**
         * Remueve TODOS los espacios (inicio, final y enmedio) de la cadena
         */
        fun String.cleanAllSpaces(): String {
            return this.replace("\\s+".toRegex(), "")
        }
    }
}
