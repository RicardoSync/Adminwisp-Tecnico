package softwarescobedo.com.mx.app_tecnico.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import softwarescobedo.com.mx.app_tecnico.data.SettingsRepository
import softwarescobedo.com.mx.app_tecnico.data.TechnicianSettings

data class SettingsUiState(
    // Campos editables del formulario
    val inputUrlBase: String = "https://miwispro.net/",
    val inputSubdominio: String = "",
    val inputToken: String = "",
    val inputIdUsuario: String = "",
    
    // Configuración guardada actualmente en almacenamiento local
    val savedSettings: TechnicianSettings = TechnicianSettings(),
    val hasSavedSettings: Boolean = false,
    
    // Estados auxiliares de UI
    val isTokenVisible: Boolean = false,
    val userMessage: String? = null,
    val isEditing: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        // Cargar y observar (READ) los datos locales de forma continua
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { saved ->
                val hasSaved = saved.subdominio.isNotBlank() || 
                               saved.token.isNotBlank() || 
                               saved.idUsuario.isNotBlank()

                _uiState.update { currentState ->
                    // Si el usuario aún no está editando activamente un borrador, precargar los campos
                    if (!currentState.isEditing) {
                        currentState.copy(
                            inputUrlBase = if (saved.urlBase.isBlank()) "https://miwispro.net/" else saved.urlBase,
                            inputSubdominio = saved.subdominio,
                            inputToken = saved.token,
                            inputIdUsuario = saved.idUsuario,
                            savedSettings = saved,
                            hasSavedSettings = hasSaved
                        )
                    } else {
                        currentState.copy(
                            savedSettings = saved,
                            hasSavedSettings = hasSaved
                        )
                    }
                }
            }
        }
    }

    fun onUrlBaseChange(newValue: String) {
        _uiState.update { it.copy(inputUrlBase = newValue, isEditing = true) }
    }

    fun onSubdominioChange(newValue: String) {
        _uiState.update { it.copy(inputSubdominio = newValue, isEditing = true) }
    }

    fun onTokenChange(newValue: String) {
        _uiState.update { it.copy(inputToken = newValue, isEditing = true) }
    }

    fun onIdUsuarioChange(newValue: String) {
        _uiState.update { it.copy(inputIdUsuario = newValue, isEditing = true) }
    }

    fun toggleTokenVisibility() {
        _uiState.update { it.copy(isTokenVisible = !it.isTokenVisible) }
    }

    /**
     * OPERACIÓN CREAR / ACTUALIZAR (CREATE / UPDATE)
     * Elimina TODOS los espacios (al inicio, al final o en medio) antes de guardar.
     */
    fun saveSettings() {
        val cleanUrl = _uiState.value.inputUrlBase.cleanAllSpaces().let {
            if (it.isEmpty()) "https://miwispro.net/" else it
        }
        val cleanSubdominio = _uiState.value.inputSubdominio.cleanAllSpaces()
        val cleanToken = _uiState.value.inputToken.cleanAllSpaces()
        val cleanIdUsuario = _uiState.value.inputIdUsuario.cleanAllSpaces()

        val settingsToSave = TechnicianSettings(
            urlBase = cleanUrl,
            subdominio = cleanSubdominio,
            token = cleanToken,
            idUsuario = cleanIdUsuario
        )

        viewModelScope.launch {
            repository.saveSettings(settingsToSave)
            _uiState.update {
                it.copy(
                    inputUrlBase = cleanUrl,
                    inputSubdominio = cleanSubdominio,
                    inputToken = cleanToken,
                    inputIdUsuario = cleanIdUsuario,
                    isEditing = false,
                    userMessage = "¡Configuración guardada con éxito!"
                )
            }
        }
    }

    /**
     * OPERACIÓN ELIMINAR (DELETE / CLEAR)
     */
    fun deleteSettings() {
        viewModelScope.launch {
            repository.clearSettings()
            _uiState.update {
                it.copy(
                    inputUrlBase = "https://miwispro.net/",
                    inputSubdominio = "",
                    inputToken = "",
                    inputIdUsuario = "",
                    isEditing = false,
                    userMessage = "Configuración eliminada."
                )
            }
        }
    }

    /**
     * OPERACIÓN RESTAURAR / CANCELAR EDICIÓN (READ REFRESH)
     */
    fun resetFormToSaved() {
        val saved = _uiState.value.savedSettings
        _uiState.update {
            it.copy(
                inputUrlBase = if (saved.urlBase.isBlank()) "https://miwispro.net/" else saved.urlBase,
                inputSubdominio = saved.subdominio,
                inputToken = saved.token,
                inputIdUsuario = saved.idUsuario,
                isEditing = false,
                userMessage = "Campos restaurados a los valores guardados."
            )
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    private fun String.cleanAllSpaces(): String {
        return this.replace("\\s+".toRegex(), "")
    }
}
