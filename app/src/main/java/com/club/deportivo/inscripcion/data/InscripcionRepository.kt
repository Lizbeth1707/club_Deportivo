package com.club.deportivo.inscripcion.data

import com.club.deportivo.inscripcion.model.CampeonatoConEquipos
import com.club.deportivo.inscripcion.model.CampeonatoEntity
import com.club.deportivo.inscripcion.model.DelegadoEntity
import com.club.deportivo.inscripcion.model.EquipoEntity
import com.club.deportivo.inscripcion.model.EquipoInscritoInfo
import com.club.deportivo.inscripcion.model.EstadoEquipo
import com.club.deportivo.inscripcion.model.InscripcionEquipoEntity
import com.club.deportivo.inscripcion.model.UsuarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class InscripcionRepository(private val dao: InscripcionDao) {

    val campeonatos: Flow<List<CampeonatoEntity>> = dao.obtenerCampeonatos()
    val equipos: Flow<List<EquipoEntity>> = dao.obtenerEquipos()
    val usuarios: Flow<List<UsuarioEntity>> = dao.obtenerUsuarios()

    suspend fun guardarCampeonato(campeonato: CampeonatoEntity): Long = withContext(Dispatchers.IO) {
        dao.insertarCampeonato(campeonato)
    }

    suspend fun guardarDelegado(delegado: DelegadoEntity): Long = withContext(Dispatchers.IO) {
        dao.insertarDelegado(delegado)
    }

    suspend fun actualizarNombreDelegado(dni: String, nombres: String): Int = withContext(Dispatchers.IO) {
        dao.actualizarNombreDelegado(dni, nombres)
    }

    suspend fun obtenerDelegadoPorDni(dni: String): DelegadoEntity? = withContext(Dispatchers.IO) {
        dao.obtenerDelegadoPorDni(dni)
    }

    suspend fun guardarUsuario(usuario: UsuarioEntity): Long = withContext(Dispatchers.IO) {
        dao.insertarUsuario(usuario)
    }

    suspend fun obtenerPrimerUsuario(): UsuarioEntity? = withContext(Dispatchers.IO) {
        dao.obtenerPrimerUsuario()
    }

    suspend fun guardarEquipo(equipo: EquipoEntity): Long = withContext(Dispatchers.IO) {
        dao.insertarEquipo(equipo)
    }

    suspend fun obtenerEquipoPorId(id: Int): EquipoEntity? = withContext(Dispatchers.IO) {
        dao.obtenerEquipoPorId(id)
    }

    suspend fun obtenerEquipoPorDelegado(dni: String): EquipoEntity? = withContext(Dispatchers.IO) {
        dao.obtenerEquipoPorDelegado(dni)
    }

    suspend fun obtenerCampeonatoPorId(id: Int): CampeonatoEntity? = withContext(Dispatchers.IO) {
        dao.obtenerCampeonatoPorId(id)
    }

    suspend fun inscribirEquipo(idCampeonato: Int, idEquipo: Int, registradoPor: Int): Result<Long> = withContext(Dispatchers.IO) {
        val inscripcion = InscripcionEquipoEntity(
            idCampeonato = idCampeonato,
            idEquipo = idEquipo,
            fechaInscripcion = System.currentTimeMillis(),
            registradoPor = registradoPor
        )
        val result = dao.inscribirEquipo(inscripcion)
        if (result != -1L) {
            Result.success(result)
        } else {
            Result.failure(Exception("El equipo ya se encuentra inscrito en este campeonato."))
        }
    }

    suspend fun eliminarInscripcionPorIds(idEquipo: Int, idCampeonato: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val rows = dao.eliminarInscripcionPorIds(idEquipo, idCampeonato)
            if (rows > 0) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("No se encontró el registro de inscripción a eliminar."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun obtenerCampeonatoConEquipos(idCampeonato: Int): Flow<CampeonatoConEquipos?> {
        return dao.obtenerCampeonatoConEquipos(idCampeonato)
    }

    fun obtenerEquiposInscritosPorCampeonato(idCampeonato: Int): Flow<List<EquipoEntity>> {
        return dao.obtenerEquiposInscritosPorCampeonato(idCampeonato)
    }

    fun obtenerEquiposInscritosConDetalles(): Flow<List<EquipoInscritoInfo>> {
        return dao.obtenerEquiposInscritosConDetalles()
    }

    fun obtenerEquiposInscritosPorDelegado(dniDelegado: String): Flow<List<EquipoInscritoInfo>> {
        return dao.obtenerEquiposInscritosPorDelegado(dniDelegado)
    }

    suspend fun actualizarEquipoYDelegado(
        equipoId: Int,
        nuevoNombreEquipo: String,
        nuevoDniDelegado: String,
        nuevoNombreDelegado: String,
        nuevaLogotipoUrl: String,
        nuevoEstado: EstadoEquipo
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val equipoActual = dao.obtenerEquipoPorId(equipoId)
                ?: return@withContext Result.failure(Exception("Equipo no encontrado."))

            val dniAnterior = equipoActual.dniDelegado

            if (dniAnterior != nuevoDniDelegado) {
                val otroEquipo = dao.obtenerEquipoPorDelegado(nuevoDniDelegado)
                if (otroEquipo != null && otroEquipo.idEquipo != equipoId) {
                    return@withContext Result.failure(Exception("El DNI del delegado ($nuevoDniDelegado) ya pertenece a otro equipo (${otroEquipo.nombre})."))
                }
                dao.insertarDelegado(DelegadoEntity(dni = nuevoDniDelegado, nombres = nuevoNombreDelegado))
            } else {
                dao.actualizarNombreDelegado(dniAnterior, nuevoNombreDelegado)
            }

            val equipoActualizado = equipoActual.copy(
                nombre = nuevoNombreEquipo.trim(),
                dniDelegado = nuevoDniDelegado,
                logotipoUrl = nuevaLogotipoUrl.trim().ifEmpty { "https://default.logo.url" },
                estado = nuevoEstado
            )
            dao.actualizarEquipo(equipoActualizado)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
