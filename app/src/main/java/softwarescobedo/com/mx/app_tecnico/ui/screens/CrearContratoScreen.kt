package softwarescobedo.com.mx.app_tecnico.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import softwarescobedo.com.mx.app_tecnico.ui.contratos.CrearContratoViewModel
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearContratoScreen(
    viewModel: CrearContratoViewModel = viewModel(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Launcher de Permisos de Ubicación
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            obtenerUbicacionActual(context) { coords ->
                viewModel.onCoordenadasChanged(coords)
            }
        } else {
            Toast.makeText(context, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }

    fun solicitarUbicacion() {
        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            obtenerUbicacionActual(context) { coords ->
                viewModel.onCoordenadasChanged(coords)
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Manejo de errores vía Snackbar
    LaunchedEffect(state.submitError) {
        state.submitError?.let { err ->
            snackbarHostState.showSnackbar(err)
        }
    }

    if (state.isLoadingCatalogs) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Cargando paquetes y comunidades...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        return
    }

    if (state.catalogsError != null && state.paquetes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Error de Conexión",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.catalogsError ?: "No se pudieron obtener los catálogos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.loadCatalogs() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reintentar")
                    }
                }
            }
        }
        return
    }

    // Modal de éxito cuando el contrato se registra con éxito
    state.createdContract?.let { contrato ->
        AlertDialog(
            onDismissRequest = { viewModel.resetForm() },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Éxito",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "¡Contrato Creado Exitosamente!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Folio: ${contrato.folio ?: "N/A"}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cliente: ${contrato.nombreCompleto ?: "N/A"}")
                    Text("Teléfono: ${contrato.telefono ?: "N/A"}")
                    Text("Paquete: ${contrato.nombrePaquete ?: "N/A"}")
                    Text("Costo Instalación: $${contrato.costoInstalacion ?: "0.00"}")
                    Text("Estado: ${contrato.estado ?: "pendiente"}")
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.resetForm() }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Crear Otro Contrato")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- SECCIÓN 1: SELECCIÓN DE COMUNIDAD Y PAQUETE ---
        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "1. Selección de Plan y Ubicación",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Select Comunidad
                var expComunidad by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expComunidad,
                    onExpandedChange = { expComunidad = !expComunidad }
                ) {
                    OutlinedTextField(
                        value = state.selectedComunidad?.nombre ?: "Seleccionar Comunidad",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Comunidad") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expComunidad) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expComunidad,
                        onDismissRequest = { expComunidad = false }
                    ) {
                        state.comunidades.forEach { comunidad ->
                            DropdownMenuItem(
                                text = { Text(comunidad.nombre ?: "Sin nombre") },
                                onClick = {
                                    viewModel.onComunidadSelected(comunidad)
                                    expComunidad = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Select Paquete
                var expPaquete by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expPaquete,
                    onExpandedChange = { expPaquete = !expPaquete }
                ) {
                    val paqueteText = state.selectedPaquete?.let {
                        "${it.nombrePlan ?: it.nombre} - $${it.precioFormateado ?: it.precio?.toString() ?: "0.00"}"
                    } ?: "Seleccionar Paquete *"

                    OutlinedTextField(
                        value = paqueteText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Paquete / Plan *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expPaquete) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expPaquete,
                        onDismissRequest = { expPaquete = false }
                    ) {
                        state.paquetes.forEach { paquete ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = paquete.nombrePlan ?: paquete.nombre ?: "",
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Precio: $${paquete.precioFormateado ?: paquete.precio} | Velocidad: ${paquete.velocidad ?: ""}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.onPaqueteSelected(paquete)
                                    expPaquete = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Select Servicio Extra (Opcional)
                var expServicioExtra by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expServicioExtra,
                    onExpandedChange = { expServicioExtra = !expServicioExtra }
                ) {
                    val servicioExtraText = state.selectedServicioExtra?.let {
                        "${it.nombre} - $${it.precioFormateado ?: it.precio?.toString() ?: "0.00"}"
                    } ?: "Ninguno / Sin servicio extra"

                    OutlinedTextField(
                        value = servicioExtraText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Servicio Extra (Opcional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expServicioExtra) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expServicioExtra,
                        onDismissRequest = { expServicioExtra = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Ninguno / Sin servicio extra", fontWeight = FontWeight.Medium) },
                            onClick = {
                                viewModel.onServicioExtraSelected(null)
                                expServicioExtra = false
                            }
                        )
                        state.serviciosExtra.forEach { servicio ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = servicio.nombre ?: "",
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!servicio.descripcion.isNullOrBlank()) {
                                            Text(
                                                text = servicio.descripcion,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Text(
                                            text = "Precio: $${servicio.precioFormateado ?: servicio.precio}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.onServicioExtraSelected(servicio)
                                    expServicioExtra = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- SECCIÓN 2: DATOS DEL CLIENTE (UNO DEBAJO DE OTRO) ---
        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "2. Datos del Cliente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.nombreCompleto,
                    onValueChange = { viewModel.onNombreCompletoChanged(it) },
                    label = { Text("Nombre Completo *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.telefono,
                    onValueChange = { viewModel.onTelefonoChanged(it) },
                    label = { Text("Teléfono *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.telefonoSecundario,
                    onValueChange = { viewModel.onTelefonoSecundarioChanged(it) },
                    label = { Text("Teléfono Secundario") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.dniRfc,
                    onValueChange = { viewModel.onDniRfcChanged(it) },
                    label = { Text("DNI / RFC") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.email,
                    onValueChange = { viewModel.onEmailChanged(it) },
                    label = { Text("Correo Electrónico") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.direccion,
                    onValueChange = { viewModel.onDireccionChanged(it) },
                    label = { Text("Dirección Completa *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- SECCIÓN 3: DETALLES DEL SERVICIO (UNO DEBAJO DE OTRO) ---
        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "3. Detalles del Servicio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Campo Coordenadas GPS con Botón para obtener ubicación actual
                OutlinedTextField(
                    value = state.coordenadas,
                    onValueChange = { viewModel.onCoordenadasChanged(it) },
                    label = { Text("Coordenadas GPS") },
                    placeholder = { Text("Ej. 19.432608, -99.133209") },
                    trailingIcon = {
                        IconButton(onClick = { solicitarUbicacion() }) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Obtener Ubicación GPS",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedButton(
                    onClick = { solicitarUbicacion() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Obtener Coordenadas Actuales GPS")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.costoInstalacion,
                    onValueChange = { viewModel.onCostoInstalacionChanged(it) },
                    label = { Text("Costo Instalación ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.diaCorte,
                    onValueChange = { viewModel.onDiaCorteChanged(it) },
                    label = { Text("Día de Corte") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Selector de Fecha de Contrato (Abre Calendario)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.fechaContrato,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha de Contrato") },
                        trailingIcon = {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Seleccionar Fecha Contrato")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Box transparente para interceptar click y abrir DatePicker sin abrir teclado
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                mostrarSelectorFecha(context, state.fechaContrato) { fechaSel ->
                                    viewModel.onFechaContratoChanged(fechaSel)
                                }
                            }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selector de Fecha de Instalación Programada (Abre Calendario)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = state.fechaInstalacionProgramada,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha Instalación Programada") },
                        placeholder = { Text("Seleccionar Fecha") },
                        trailingIcon = {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Seleccionar Fecha Instalación")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Box transparente para interceptar click y abrir DatePicker sin abrir teclado
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                mostrarSelectorFecha(context, state.fechaInstalacionProgramada) { fechaSel ->
                                    viewModel.onFechaInstalacionProgramadaChanged(fechaSel)
                                }
                            }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.observaciones,
                    onValueChange = { viewModel.onObservacionesChanged(it) },
                    label = { Text("Observaciones / Notas") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- BOTÓN FINAL DE REGISTRO ---
        Button(
            onClick = { viewModel.crearContrato() },
            enabled = !state.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Creando Contrato...")
            } else {
                Icon(Icons.Default.PersonAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GUARDAR Y CREAR CONTRATO",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * Muestra el selector / calendario de fecha de Android pre-seleccionando año y mes actuales.
 */
private fun mostrarSelectorFecha(
    context: Context,
    fechaActualStr: String,
    onFechaSeleccionada: (String) -> Unit
) {
    val cal = Calendar.getInstance()
    if (fechaActualStr.isNotBlank()) {
        try {
            val partes = fechaActualStr.split("-")
            if (partes.size == 3) {
                cal.set(Calendar.YEAR, partes[0].toInt())
                cal.set(Calendar.MONTH, partes[1].toInt() - 1)
                cal.set(Calendar.DAY_OF_MONTH, partes[2].toInt())
            }
        } catch (_: Exception) {}
    }

    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val day = cal.get(Calendar.DAY_OF_MONTH)

    DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            val fechaFormateada = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
            onFechaSeleccionada(fechaFormateada)
        },
        year,
        month,
        day
    ).show()
}

/**
 * Obtiene la ubicación GPS del dispositivo usando el LocationManager del sistema.
 */
private fun obtenerUbicacionActual(
    context: Context,
    onUbicacionObtenida: (String) -> Unit
) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (locationManager == null) {
        Toast.makeText(context, "Servicio de ubicación no disponible", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            Toast.makeText(context, "No hay permisos de ubicación concedidos", Toast.LENGTH_SHORT).show()
            return
        }

        val gpsLoc = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        } else null

        val netLoc = if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } else null

        val loc = gpsLoc ?: netLoc

        if (loc != null) {
            val coordsStr = String.format(Locale.US, "%.6f, %.6f", loc.latitude, loc.longitude)
            onUbicacionObtenida(coordsStr)
            Toast.makeText(context, "Ubicación obtenida exitosamente", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Obteniendo señal GPS...", Toast.LENGTH_SHORT).show()
            locationManager.requestSingleUpdate(
                LocationManager.NETWORK_PROVIDER,
                { location ->
                    val coordsStr = String.format(Locale.US, "%.6f, %.6f", location.latitude, location.longitude)
                    onUbicacionObtenida(coordsStr)
                    Toast.makeText(context, "Ubicación actualizada", Toast.LENGTH_SHORT).show()
                },
                Looper.getMainLooper()
            )
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error al obtener ubicación: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
