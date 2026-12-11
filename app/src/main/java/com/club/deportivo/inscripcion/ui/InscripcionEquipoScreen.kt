package com.club.deportivo.inscripcion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import com.club.deportivo.inscripcion.model.EstadoCampeonato
import com.club.deportivo.inscripcion.model.EstadoEquipo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InscripcionEquipoScreen(
    viewModel: InscripcionEquipoViewModel,
    modifier: Modifier = Modifier,
    onNavigateToEquiposInscritos: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    var nombreEquipo by remember { mutableStateOf("") }
    var dniDelegado by remember { mutableStateOf("") }
    var nombreDelegado by remember { mutableStateOf("") }
    var logotipoUrl by remember { mutableStateOf("") }
    var estadoEquipo by remember { mutableStateOf(EstadoEquipo.ACTIVO) }
    var expandedCampeonato by remember { mutableStateOf(false) }
    var expandedUsuario by remember { mutableStateOf(false) }
    var expandedEstado by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inscripción de Equipos") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Error / Success Messages
            uiState.errorMessage?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            uiState.successMessage?.let { msg ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text(
                        text = "✓ $msg",
                        color = Color(android.graphics.Color.parseColor("#006400")),
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Campeonato Dropdown & New Championship Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExposedDropdownMenuBox(
                    expanded = expandedCampeonato,
                    onExpandedChange = { expandedCampeonato = !expandedCampeonato },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = uiState.campeonatoSeleccionado?.denominacion ?: "Seleccione un campeonato",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Campeonato") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCampeonato) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCampeonato,
                        onDismissRequest = { expandedCampeonato = false }
                    ) {
                        uiState.campeonatos.forEach { campeonato ->
                            DropdownMenuItem(
                                text = { Text("${campeonato.denominacion} (${campeonato.temporada})") },
                                onClick = {
                                    viewModel.seleccionarCampeonato(campeonato)
                                    expandedCampeonato = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.mostrarDialogoNuevoCampeonato(true) },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("+ Torneo")
                }
            }

            // Usuario Dropdown & New User Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExposedDropdownMenuBox(
                    expanded = expandedUsuario,
                    onExpandedChange = { expandedUsuario = !expandedUsuario },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = uiState.usuarioSeleccionado?.email ?: "Seleccione el usuario registrador",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Registrado Por (Usuario)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedUsuario) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedUsuario,
                        onDismissRequest = { expandedUsuario = false }
                    ) {
                        uiState.usuarios.forEach { usuario ->
                            DropdownMenuItem(
                                text = { Text("${usuario.email} (ID: ${usuario.idUsuario})") },
                                onClick = {
                                    viewModel.seleccionarUsuario(usuario)
                                    expandedUsuario = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.mostrarDialogoNuevoUsuario(true) },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("+ Usuario")
                }
            }

            // Dialog for New Championship
            if (uiState.showNuevoCampeonatoDialog) {
                var denominacion by remember { mutableStateOf("") }
                var temporada by remember { mutableStateOf("") }
                var anio by remember { mutableStateOf("2026") }
                var puntosVictoria by remember { mutableStateOf("3") }
                var puntosEmpate by remember { mutableStateOf("1") }
                var estadoCampeonato by remember { mutableStateOf(EstadoCampeonato.PLANIFICADO) }
                var expandedEstadoCamp by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { viewModel.mostrarDialogoNuevoCampeonato(false) },
                    title = { Text("Nuevo Campeonato") },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            OutlinedTextField(
                                value = denominacion,
                                onValueChange = { denominacion = it },
                                label = { Text("Denominación") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = temporada,
                                onValueChange = { temporada = it },
                                label = { Text("Temporada (ej. 2026-I)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = anio,
                                onValueChange = { anio = it },
                                label = { Text("Año") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = puntosVictoria,
                                onValueChange = { puntosVictoria = it },
                                label = { Text("Puntos por Victoria") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = puntosEmpate,
                                onValueChange = { puntosEmpate = it },
                                label = { Text("Puntos por Empate") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            ExposedDropdownMenuBox(
                                expanded = expandedEstadoCamp,
                                onExpandedChange = { expandedEstadoCamp = !expandedEstadoCamp }
                            ) {
                                OutlinedTextField(
                                    value = estadoCampeonato.name,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Estado") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEstadoCamp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedEstadoCamp,
                                    onDismissRequest = { expandedEstadoCamp = false }
                                ) {
                                    EstadoCampeonato.entries.forEach { estado ->
                                        DropdownMenuItem(
                                            text = { Text(estado.name) },
                                            onClick = {
                                                estadoCampeonato = estado
                                                expandedEstadoCamp = false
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
                                viewModel.guardarCampeonato(
                                    denominacion = denominacion,
                                    temporada = temporada,
                                    anioStr = anio,
                                    puntosVictoriaStr = puntosVictoria,
                                    puntosEmpateStr = puntosEmpate,
                                    estado = estadoCampeonato
                                )
                            }
                        ) {
                            Text("Guardar")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.mostrarDialogoNuevoCampeonato(false) }
                        ) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // Dialog for New User
            if (uiState.showNuevoUsuarioDialog) {
                var emailUsuario by remember { mutableStateOf("") }

                AlertDialog(
                    onDismissRequest = { viewModel.mostrarDialogoNuevoUsuario(false) },
                    title = { Text("Nuevo Usuario Registrador") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = emailUsuario,
                                onValueChange = { emailUsuario = it },
                                label = { Text("Correo Electrónico") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.guardarUsuario(emailUsuario) }
                        ) {
                            Text("Guardar")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.mostrarDialogoNuevoUsuario(false) }
                        ) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Registrar Nuevo Equipo", style = MaterialTheme.typography.titleMedium)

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

            // Estado Equipo Dropdown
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

            Button(
                onClick = {
                    viewModel.registrarEInscribirEquipo(
                        nombreEquipo = nombreEquipo,
                        dniDelegado = dniDelegado,
                        nombreDelegado = nombreDelegado,
                        logotipoUrl = logotipoUrl,
                        estado = estadoEquipo
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Inscribir Equipo")
                }
            }

            Button(
                onClick = { onNavigateToEquiposInscritos() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Ver y Gestionar Equipos Inscritos")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Equipos Inscritos en el Campeonato", style = MaterialTheme.typography.titleMedium)

            if (uiState.equiposInscritos.isEmpty()) {
                Text(
                    text = "Aún no hay equipos inscritos en este torneo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.equiposInscritos.forEach { equipo ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = equipo.logotipoUrl.ifEmpty { "https://default.logo.url" },
                                    contentDescription = "Logotipo de ${equipo.nombre}",
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop,
                                    placeholder = painterResource(id = R.drawable.ic_escudo),
                                    error = painterResource(id = R.drawable.ic_escudo)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = equipo.nombre, style = MaterialTheme.typography.titleSmall)
                                    Text(text = "Delegado DNI: ${equipo.dniDelegado}", style = MaterialTheme.typography.bodySmall)
                                    Text(text = "Estado: ${equipo.estado}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
