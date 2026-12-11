package com.club.deportivo.inscripcion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.club.deportivo.R
import com.club.deportivo.inscripcion.model.EquipoInscritoInfo
import com.club.deportivo.inscripcion.model.EstadoEquipo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposInscritosScreen(
    viewModel: EquiposInscritosViewModel,
    modifier: Modifier = Modifier,
    onVerJugadores: (Int, String) -> Unit = { _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()

    var expandedFiltro by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.esAdmin) "Gestión de Equipos Inscritos" else "Mis Equipos Inscritos") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Error / Success Messages
            uiState.errorMessage?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(text = msg, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }
            uiState.successMessage?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text(text = "✓ $msg", color = Color(android.graphics.Color.parseColor("#006400")), modifier = Modifier.padding(12.dp))
                }
            }

            // Filter Dropdown (Championship)
            ExposedDropdownMenuBox(
                expanded = expandedFiltro,
                onExpandedChange = { expandedFiltro = !expandedFiltro }
            ) {
                OutlinedTextField(
                    value = uiState.campeonatoFiltro?.denominacion ?: "Todos los campeonatos",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filtrar por Campeonato") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFiltro) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedFiltro,
                    onDismissRequest = { expandedFiltro = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Todos los campeonatos") },
                        onClick = {
                            viewModel.seleccionarCampeonatoFiltro(null)
                            expandedFiltro = false
                        }
                    )
                    uiState.campeonatos.forEach { campeonato ->
                        DropdownMenuItem(
                            text = { Text(campeonato.denominacion) },
                            onClick = {
                                viewModel.seleccionarCampeonatoFiltro(campeonato)
                                expandedFiltro = false
                            }
                        )
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.actualizarQueryBusqueda(it) },
                label = { Text("Buscar por nombre o DNI de delegado") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // List of Filtered Teams
            if (uiState.equiposFiltrados.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No se encontraron equipos inscritos", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.equiposFiltrados) { info ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = info.equipo.logotipoUrl.ifEmpty { "https://default.logo.url" },
                                        contentDescription = "Logotipo",
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(id = R.drawable.ic_escudo),
                                        error = painterResource(id = R.drawable.ic_escudo)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = info.equipo.nombre, style = MaterialTheme.typography.titleMedium)
                                        Text(text = "Delegado: ${info.nombresDelegado} (${info.equipo.dniDelegado})", style = MaterialTheme.typography.bodySmall)
                                        Text(text = "Estado: ${info.equipo.estado} | Torneo: ${info.denominacionCampeonato}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    if (uiState.esAdmin) {
                                        Row {
                                            IconButton(onClick = { viewModel.iniciarEdicion(info) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Editar Equipo", tint = MaterialTheme.colorScheme.secondary)
                                            }
                                            IconButton(onClick = { viewModel.solicitarEliminacion(info) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Eliminar Inscripción", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { onVerJugadores(info.equipo.idEquipo, info.equipo.nombre) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AccountBox, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ver / Añadir Jugadores")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Edit Dialog
        if (uiState.equipoEditando != null && uiState.esAdmin) {
            EditarEquipoDialog(
                equipoInfo = uiState.equipoEditando!!,
                nombreDelegadoInicial = uiState.nombreDelegadoEditando,
                isLoading = uiState.isLoading,
                onDismiss = { viewModel.cerrarEdicion() },
                onSave = { nombre, dni, delegadoNom, logo, estado ->
                    viewModel.guardarEdicionEquipo(nombre, dni, delegadoNom, logo, estado)
                }
            )
        }

        // Delete Confirmation Dialog
        if (uiState.equipoAEliminar != null && uiState.esAdmin) {
            val info = uiState.equipoAEliminar!!
            AlertDialog(
                onDismissRequest = { viewModel.cancelarEliminacion() },
                title = { Text("Confirmar Desinscripción") },
                text = {
                    Text("¿Está seguro de que desea eliminar la inscripción del equipo '${info.equipo.nombre}' del campeonato '${info.denominacionCampeonato}'?")
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmarEliminacion() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        enabled = !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onError)
                        } else {
                            Text("Desinscribir / Eliminar")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { viewModel.cancelarEliminacion() },
                        enabled = !uiState.isLoading
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarEquipoDialog(
    equipoInfo: EquipoInscritoInfo,
    nombreDelegadoInicial: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, EstadoEquipo) -> Unit
) {
    var nombreEquipo by remember { mutableStateOf(equipoInfo.equipo.nombre) }
    var dniDelegado by remember { mutableStateOf(equipoInfo.equipo.dniDelegado) }
    var nombreDelegado by remember { mutableStateOf(nombreDelegadoInicial) }
    var logotipoUrl by remember { mutableStateOf(equipoInfo.equipo.logotipoUrl) }
    var estadoEquipo by remember { mutableStateOf(equipoInfo.equipo.estado) }
    var expandedEstado by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Equipo") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = nombreEquipo,
                    onValueChange = { nombreEquipo = it },
                    label = { Text("Nombre del Equipo") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dniDelegado,
                    onValueChange = { dniDelegado = it },
                    label = { Text("DNI del Delegado") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nombreDelegado,
                    onValueChange = { nombreDelegado = it },
                    label = { Text("Nombres del Delegado") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = logotipoUrl,
                    onValueChange = { logotipoUrl = it },
                    label = { Text("URL del Logotipo") },
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expandedEstado,
                    onExpandedChange = { expandedEstado = !expandedEstado }
                ) {
                    OutlinedTextField(
                        value = estadoEquipo.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado del Equipo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEstado) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedEstado,
                        onDismissRequest = { expandedEstado = false }
                    ) {
                        EstadoEquipo.entries.forEach { estado ->
                            DropdownMenuItem(
                                text = { Text(estado.name) },
                                onClick = {
                                    estadoEquipo = estado
                                    expandedEstado = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(nombreEquipo, dniDelegado, nombreDelegado, logotipoUrl, estadoEquipo)
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("Guardar Cambios")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancelar")
            }
        }
    )
}
