package com.club.deportivo.inscripcion.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.club.deportivo.inscripcion.data.InscripcionRepository
import com.club.deportivo.inscripcion.model.CampeonatoEntity
import com.club.deportivo.inscripcion.model.DelegadoEntity
import com.club.deportivo.inscripcion.model.EquipoEntity
import com.club.deportivo.inscripcion.model.EstadoCampeonato
import com.club.deportivo.inscripcion.model.EstadoEquipo
import com.club.deportivo.inscripcion.model.UsuarioEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InscripcionUiState(
    val campeonatos: List<CampeonatoEntity> = emptyList(),
    val campeonatoSeleccionado: CampeonatoEntity? = null,
    val usuarios: List<UsuarioEntity> = emptyList(),
    val usuarioSeleccionado: UsuarioEntity? = null,
    val equiposInscritos: List<EquipoEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showNuevoCampeonatoDialog: Boolean = false,
    val showNuevoUsuarioDialog: Boolean = false
)

class InscripcionEquipoViewModel(private val repository: InscripcionRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(InscripcionUiState())
    val uiState: StateFlow<InscripcionUiState> = _uiState.asStateFlow()

    private val _campeonatoSeleccionadoId = MutableStateFlow<Int?>(null)

    init {
        observarCampeonatos()
        observarUsuarios()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observarCampeonatos() {
        viewModelScope.launch {
            repository.campeonatos.collectLatest { lista ->
                _uiState.update { state ->
                    val seleccionado = state.campeonatoSeleccionado ?: lista.firstOrNull()
                    if (seleccionado != null && state.campeonatoSeleccionado == null) {
                        _campeonatoSeleccionadoId.value = seleccionado.idCampeonato
                    }
                    state.copy(campeonatos = lista, campeonatoSeleccionado = seleccionado)
                }
            }
        }

        viewModelScope.launch {
            _campeonatoSeleccionadoId
                .filterNotNull()
                .flatMapLatest { idCampeonato ->
                    repository.obtenerEquiposInscritosPorCampeonato(idCampeonato)
                }
                .collectLatest { equipos ->
                    _uiState.update { it.copy(equiposInscritos = equipos) }
                }
        }
    }

    private fun observarUsuarios() {
        viewModelScope.launch {
            repository.usuarios.collectLatest { lista ->
                _uiState.update { state ->
                    val seleccionado = state.usuarioSeleccionado ?: lista.firstOrNull()
                    state.copy(usuarios = lista, usuarioSeleccionado = seleccionado)
                }
            }
        }
    }

    fun seleccionarCampeonato(campeonato: CampeonatoEntity) {
        _uiState.update { it.copy(campeonatoSeleccionado = campeonato, errorMessage = null, successMessage = null) }
        _campeonatoSeleccionadoId.value = campeonato.idCampeonato
    }

    fun seleccionarUsuario(usuario: UsuarioEntity) {
        _uiState.update { it.copy(usuarioSeleccionado = usuario) }
    }

    fun mostrarDialogoNuevoCampeonato(mostrar: Boolean) {
        _uiState.update { it.copy(showNuevoCampeonatoDialog = mostrar, errorMessage = null) }
    }

    fun mostrarDialogoNuevoUsuario(mostrar: Boolean) {
        _uiState.update { it.copy(showNuevoUsuarioDialog = mostrar, errorMessage = null) }
    }

    fun guardarUsuario(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Ingrese un correo electrónico válido para el usuario.") }
            return
        }
        viewModelScope.launch {
            try {
                val id = repository.guardarUsuario(UsuarioEntity(email = email.trim())).toInt()
                val nuevoUsuario = UsuarioEntity(idUsuario = id, email = email.trim())
                _uiState.update {
                    it.copy(
                        showNuevoUsuarioDialog = false,
                        usuarioSeleccionado = nuevoUsuario,
                        successMessage = "¡Usuario '${nuevoUsuario.email}' creado correctamente!"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Error al crear usuario: ${e.localizedMessage}") }
            }
        }
    }

    fun guardarCampeonato(
        denominacion: String,
        temporada: String,
        anioStr: String,
        puntosVictoriaStr: String,
        puntosEmpateStr: String,
        estado: EstadoCampeonato
    ) {
        if (denominacion.isBlank() || temporada.isBlank() || anioStr.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Denominación, temporada y año son obligatorios.") }
            return
        }
        val anio = anioStr.toIntOrNull() ?: 2026
        val puntosVictoria = puntosVictoriaStr.toIntOrNull() ?: 3
        val puntosEmpate = puntosEmpateStr.toIntOrNull() ?: 1

        viewModelScope.launch {
            try {
                val nuevoCampeonato = CampeonatoEntity(
                    denominacion = denominacion.trim(),
                    temporada = temporada.trim(),
                    anio = anio,
                    fechaInicio = System.currentTimeMillis(),
                    fechaFin = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000,
                    puntosVictoria = puntosVictoria,
                    puntosEmpate = puntosEmpate,
                    estado = estado
                )
                val id = repository.guardarCampeonato(nuevoCampeonato).toInt()
                val creado = CampeonatoEntity(
                    idCampeonato = id,
                    denominacion = nuevoCampeonato.denominacion,
                    temporada = nuevoCampeonato.temporada,
                    anio = nuevoCampeonato.anio,
                    fechaInicio = nuevoCampeonato.fechaInicio,
                    fechaFin = nuevoCampeonato.fechaFin,
                    puntosVictoria = nuevoCampeonato.puntosVictoria,
                    puntosEmpate = nuevoCampeonato.puntosEmpate,
                    estado = nuevoCampeonato.estado
                )
                _uiState.update {
                    it.copy(
                        showNuevoCampeonatoDialog = false,
                        campeonatoSeleccionado = creado,
                        successMessage = "¡Campeonato '${creado.denominacion}' creado correctamente!"
                    )
                }
                _campeonatoSeleccionadoId.value = creado.idCampeonato
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Error al crear campeonato: ${e.localizedMessage}")
                }
            }
        }
    }

    fun registrarEInscribirEquipo(
        nombreEquipo: String,
        dniDelegado: String,
        nombreDelegado: String,
        logotipoUrl: String,
        estado: EstadoEquipo
    ) {
        val campeonatoActual = _uiState.value.campeonatoSeleccionado
        if (campeonatoActual == null) {
            _uiState.update { it.copy(errorMessage = "Error: Debe seleccionar un campeonato activo antes de inscribir un equipo.") }
            return
        }
        val usuarioActual = _uiState.value.usuarioSeleccionado
        if (usuarioActual == null) {
            _uiState.update { it.copy(errorMessage = "Error: Debe seleccionar o registrar el usuario que realiza la inscripción.") }
            return
        }
        if (nombreEquipo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, ingrese el nombre del equipo.") }
            return
        }
        if (dniDelegado.isBlank() || dniDelegado.length != 8) {
            _uiState.update { it.copy(errorMessage = "El DNI del delegado es obligatorio y debe tener exactamente 8 dígitos.") }
            return
        }
        if (nombreDelegado.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Por favor, ingrese el nombre y apellidos del delegado.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            try {
                // 1. Asegurar que el usuario seleccionado exista en la base de datos
                repository.guardarUsuario(usuarioActual)

                // 2. Asegurar que el delegado exista en la tabla padre 'delegado'
                repository.guardarDelegado(DelegadoEntity(dni = dniDelegado, nombres = nombreDelegado))

                // 3. Verificar si ya existe un equipo con este DNI de delegado
                val equipoExistente = repository.obtenerEquipoPorDelegado(dniDelegado)
                val idEquipo: Int

                if (equipoExistente != null) {
                    idEquipo = equipoExistente.idEquipo
                } else {
                    val equipo = EquipoEntity(
                        dniDelegado = dniDelegado,
                        nombre = nombreEquipo.trim(),
                        logotipoUrl = logotipoUrl.trim().ifEmpty { "https://default.logo.url" },
                        estado = estado
                    )
                    idEquipo = repository.guardarEquipo(equipo).toInt()
                }

                // 4. Inscribir el equipo usando el idUsuario real seleccionado
                val inscripcionResult = repository.inscribirEquipo(
                    idCampeonato = campeonatoActual.idCampeonato,
                    idEquipo = idEquipo,
                    registradoPor = usuarioActual.idUsuario
                )

                inscripcionResult.fold(
                    onSuccess = {
                        val mensaje = if (equipoExistente != null) {
                            "¡Equipo existente '${equipoExistente.nombre}' inscrito correctamente en ${campeonatoActual.denominacion}!"
                        } else {
                            "¡Equipo '$nombreEquipo' registrado e inscrito correctamente en ${campeonatoActual.denominacion}!"
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = mensaje
                            )
                        }
                    },
                    onFailure = { ex ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = ex.message ?: "El equipo ya se encuentra inscrito en este campeonato."
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error de base de datos: ${e.localizedMessage ?: "Desconocido"}"
                    )
                }
            }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
