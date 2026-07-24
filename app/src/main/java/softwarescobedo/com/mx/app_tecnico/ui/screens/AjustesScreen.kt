package softwarescobedo.com.mx.app_tecnico.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import softwarescobedo.com.mx.app_tecnico.ui.settings.SettingsUiState
import softwarescobedo.com.mx.app_tecnico.ui.settings.SettingsViewModel
import softwarescobedo.com.mx.app_tecnico.ui.theme.App_TecnicoTheme

@Composable
fun AjustesScreen(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState
) {
    val state by viewModel.uiState.collectAsState()

    // Mostrar mensajes en Snackbar cuando existan
    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    AjustesContent(
        state = state,
        onUrlBaseChange = viewModel::onUrlBaseChange,
        onSubdominioChange = viewModel::onSubdominioChange,
        onTokenChange = viewModel::onTokenChange,
        onIdUsuarioChange = viewModel::onIdUsuarioChange,
        onToggleTokenVisibility = viewModel::toggleTokenVisibility,
        onSaveSettings = viewModel::saveSettings,
        onDeleteSettings = viewModel::deleteSettings,
        onResetForm = viewModel::resetFormToSaved
    )
}

@Composable
fun AjustesContent(
    state: SettingsUiState,
    onUrlBaseChange: (String) -> Unit,
    onSubdominioChange: (String) -> Unit,
    onTokenChange: (String) -> Unit,
    onIdUsuarioChange: (String) -> Unit,
    onToggleTokenVisibility: () -> Unit,
    onSaveSettings: () -> Unit,
    onDeleteSettings: () -> Unit,
    onResetForm: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Modal de confirmación para ELIMINAR (DELETE)
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("¿Eliminar ajustes guardados?") },
            text = { Text("Esta acción borrará la URL Base, Subdominio, Token e ID de Usuario guardados en este dispositivo.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSettings()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- FORMULARIO CRUD: 4 Campos requeridos ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Configuración",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // 1. Campo: URL Base
                OutlinedTextField(
                    value = state.inputUrlBase,
                    onValueChange = onUrlBaseChange,
                    label = { Text("1. URL Base") },
                    placeholder = { Text("https://miwispro.net/") },
                    leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next
                    )
                )

                // 2. Campo: Subdominio
                OutlinedTextField(
                    value = state.inputSubdominio,
                    onValueChange = onSubdominioChange,
                    label = { Text("2. Subdominio") },
                    placeholder = { Text("empresa_demo") },
                    leadingIcon = { Icon(Icons.Default.Domain, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )

                // 3. Campo: Token
                OutlinedTextField(
                    value = state.inputToken,
                    onValueChange = onTokenChange,
                    label = { Text("3. Token de Autenticación") },
                    placeholder = { Text("sk_live_wisp_xxx...") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = onToggleTokenVisibility) {
                            Icon(
                                imageVector = if (state.isTokenVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (state.isTokenVisible) "Ocultar token" else "Mostrar token"
                            )
                        }
                    },
                    visualTransformation = if (state.isTokenVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                )

                // 4. Campo: ID Usuario
                OutlinedTextField(
                    value = state.inputIdUsuario,
                    onValueChange = onIdUsuarioChange,
                    label = { Text("4. ID Usuario (Técnico)") },
                    placeholder = { Text("1042") },
                    leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // --- ACCIONES CRUD ---
                // Botón Guardar / Actualizar (CREATE / UPDATE)
                Button(
                    onClick = onSaveSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.hasSavedSettings) "Actualizar Configuración" else "Guardar Ajustes",
                        fontSize = 16.sp
                    )
                }

                // Botones secundarios (Restaurar / Eliminar)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Restaurar / Cancelar borrador
                    if (state.isEditing) {
                        OutlinedButton(
                            onClick = onResetForm,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Deshacer")
                        }
                    }

                    // Botón Eliminar (DELETE)
                    if (state.hasSavedSettings) {
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AjustesScreenPreview() {
    App_TecnicoTheme {
        AjustesContent(
            state = SettingsUiState(
                inputUrlBase = "https://miwispro.net/",
                inputSubdominio = "miempresa",
                inputToken = "token_ejemplo_123",
                inputIdUsuario = "TEC-1042",
                hasSavedSettings = true
            ),
            onUrlBaseChange = {},
            onSubdominioChange = {},
            onTokenChange = {},
            onIdUsuarioChange = {},
            onToggleTokenVisibility = {},
            onSaveSettings = {},
            onDeleteSettings = {},
            onResetForm = {}
        )
    }
}
