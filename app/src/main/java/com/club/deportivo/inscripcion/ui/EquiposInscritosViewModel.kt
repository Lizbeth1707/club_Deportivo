package com.club.deportivo.inscripcion.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.club.deportivo.inscripcion.data.InscripcionRepository
import com.club.deportivo.inscripcion.model.CampeonatoEntity
import com.club.deportivo.inscripcion.model.EquipoInscritoInfo
import com.club.deportivo.inscripcion.model.EstadoEquipo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquiposInscritosUiState(
    val esAdmin: Boolean = true,
    val campeonatos: List<CampeonatoEntity> = emptyList(),
    val campeonatoFiltro: CampeonatoEntity? = null, // null = Todos
    val searchQuery: String = "",
    val equipos: List<EquipoInscritoInfo> = emptyList(),
    val equiposFiltrados: List<EquipoInscritoInfo> = emptyList(),
    val equipoEditando: EquipoInscritoInfo? = null,
    val equipoAEliminar: EquipoInscritoInfo? = null,
    val nombreDelegadoEditando: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class EquiposInscritosViewModel(private val repository: InscripcionRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(EquiposInscritosUiState())
    val uiState: StateFlow<EquiposInscritosUiState> = _uiState.asStateFlow()

    fun cargarConfiguracion(esAdmin: Boolean, dniDelegado: String) {
        _uiState.update { it.copy(esAdmin = esAdmin) }
        viewModelScope.launch {
            val equiposFlow = if (esAdmin || dniDelegado.isBlank()) {
                repository.obtenerEquiposInscritosConDetalles()
            } else {
                repository.obtenerEquiposInscritosPorDelegado(dniDelegado)
            }

            combine(
                repository.campeonatos,
                equiposFlow,
                _uiState
            ) { campeonatos, equiposInscritos, state ->
                val filtrados = equiposInscritos.filter { info ->
                    val matchCampeonato = state.campeonatoFiltro == null || info.idCampeonato == state.campeonatoFiltro.idCampeonato
                    val query = state.searchQuery.trim().lowercase()
                    val matchQuery = query.isEmpty() ||
                            info.equipo.nombre.lowercase().contains(query) ||
                            info.equipo.dniDelegado.contains(query) ||
                            info.nombresDelegado.lowercase().contains(query)
                    matchCampeonato && matchQuery
                }
                state.copy(
                    campeonatos = campeonatos,
                    equipos = equiposInscritos,
                    equiposFiltrados = filtrados
                )
            }.collectLatest { newState ->
                _uiState.value = newState
            }
        }
    }

    fun seleccionarCampeonatoFiltro(campeonato: CampeonatoEntity?) {
        _uiState.update { it.copy(campeonatoFiltro = campeonato, errorMessage = null, successMessage = null) }
    }

    fun actualizarQueryBusqueda(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun iniciarEdicion(equipoInfo: EquipoInscritoInfo) {
        viewModelScope.launch {
            val delegado = repository.obtenerDelegadoPorDni(equipoInfo.equipo.dniDelegado)
            _uiState.update {
                it.copy(
                    equipoEditando = equipoInfo,
                    nombreDelegadoEditando = delegado?.nombres ?: equipoInfo.nombresDelegado,
                    errorMessage = null,
                    successMessage = null
                )
            }
        }
    }

    fun cerrarEdicion() {
        _uiState.update { it.copy(equipoEditando = null, nombreDelegadoEditando = "") }
    }

    fun solicitarEliminacion(equipoInfo: EquipoInscritoInfo) {
        _uiState.update { it.copy(equipoAEliminar = equipoInfo, errorMessage = null, successMessage = null) }
    }

    fun cancelarEliminacion() {
        _uiState.update { it.copy(equipoAEliminar = null) }
    }

    fun confirmarEliminacion() {
        val aEliminar = _uiState.value.equipoAEliminar ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val res = repository.eliminarInscripcionPorIds(
                idEquipo = aEliminar.equipo.idEquipo,
                idCampeonato = aEliminar.idCampeonato
            )
            res.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            equipoAEliminar = null,
                            successMessage = "¡Equipo '${aEliminar.equipo.nombre}' desinscrito correctamente de ${aEliminar.denominacionCampeonato}!"
                        )
                    }
                },
                onFailure = { ex ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            equipoAEliminar = null,
                            errorMessage = ex.message ?: "Error al desinscribir el equipo."
                        )
                    }
                }
            )
        }
    }

    fun guardarEdicionEquipo(
        nombreEquipo: String,
        dniDelegado: String,
        nombreDelegado: String,
        logotipoUrl: String,
        estado: EstadoEquipo
    ) {
        val actual = _uiState.value.equipoEditando ?: return
        if (nombreEquipo.isBlank() || dniDelegado.isBlank() || dniDelegado.length != 8 || nombreDelegado.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Todos los campos son obligatorios. El DNI debe tener 8 dígitos.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val resultado = repository.actualizarEquipoYDelegado(
                equipoId = actual.equipo.idEquipo,
                nuevoNombreEquipo = nombreEquipo,
                nuevoDniDelegado = dniDelegado,
                nuevoNombreDelegado = nombreDelegado,
                nuevaLogotipoUrl = logotipoUrl,
                nuevoEstado = estado
            )
            resultado.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            equipoEditando = null,
                            successMessage = "¡Equipo y delegado actualizados correctamente!"
                        )
                    }
                },
                onFailure = { ex ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = ex.message ?: "Error al actualizar el equipo."
                        )
                    }
                }
            )
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
