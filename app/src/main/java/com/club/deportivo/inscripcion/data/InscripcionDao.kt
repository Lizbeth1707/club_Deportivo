package com.club.deportivo.inscripcion.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.club.deportivo.inscripcion.model.CampeonatoConEquipos
import com.club.deportivo.inscripcion.model.CampeonatoEntity
import com.club.deportivo.inscripcion.model.DelegadoEntity
import com.club.deportivo.inscripcion.model.EquipoEntity
import com.club.deportivo.inscripcion.model.EquipoInscritoInfo
import com.club.deportivo.inscripcion.model.InscripcionEquipoEntity
import com.club.deportivo.inscripcion.model.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InscripcionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertarCampeonato(campeonato: CampeonatoEntity): Long

    @Update
    fun actualizarCampeonato(campeonato: CampeonatoEntity): Int

    @Query("SELECT * FROM campeonato")
    fun obtenerCampeonatos(): Flow<List<CampeonatoEntity>>

    @Query("SELECT * FROM campeonato WHERE idCampeonato = :id LIMIT 1")
    fun obtenerCampeonatoPorId(id: Int): CampeonatoEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertarDelegado(delegado: DelegadoEntity): Long

    @Query("UPDATE delegado SET nombres = :nombres WHERE dni = :dni")
    fun actualizarNombreDelegado(dni: String, nombres: String): Int

    @Query("SELECT * FROM delegado WHERE dni = :dni LIMIT 1")
    fun obtenerDelegadoPorDni(dni: String): DelegadoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarEquipo(equipo: EquipoEntity): Long

    @Update
    fun actualizarEquipo(equipo: EquipoEntity): Int

    @Query("SELECT * FROM equipo")
    fun obtenerEquipos(): Flow<List<EquipoEntity>>

    @Query("SELECT * FROM equipo WHERE idEquipo = :id LIMIT 1")
    fun obtenerEquipoPorId(id: Int): EquipoEntity?

    @Query("SELECT * FROM equipo WHERE dniDelegado = :dni LIMIT 1")
    fun obtenerEquipoPorDelegado(dni: String): EquipoEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun inscribirEquipo(inscripcion: InscripcionEquipoEntity): Long

    @Query("DELETE FROM inscripcion_equipo WHERE idEquipo = :idEquipo AND idCampeonato = :idCampeonato")
    fun eliminarInscripcionPorIds(idEquipo: Int, idCampeonato: Int): Int

    @Transaction
    @Query("SELECT * FROM campeonato WHERE idCampeonato = :idCampeonato")
    fun obtenerCampeonatoConEquipos(idCampeonato: Int): Flow<CampeonatoConEquipos?>

    @Query("""
        SELECT e.* FROM equipo e
        INNER JOIN inscripcion_equipo ie ON e.idEquipo = ie.idEquipo
        WHERE ie.idCampeonato = :idCampeonato
    """)
    fun obtenerEquiposInscritosPorCampeonato(idCampeonato: Int): Flow<List<EquipoEntity>>

    @Query("""
        SELECT e.*, c.idCampeonato as idCampeonato, c.denominacion as denominacionCampeonato, d.nombres as nombresDelegado
        FROM equipo e
        INNER JOIN inscripcion_equipo ie ON e.idEquipo = ie.idEquipo
        INNER JOIN campeonato c ON ie.idCampeonato = c.idCampeonato
        INNER JOIN delegado d ON e.dniDelegado = d.dni
    """)
    fun obtenerEquiposInscritosConDetalles(): Flow<List<EquipoInscritoInfo>>

    @Query("""
        SELECT e.*, c.idCampeonato as idCampeonato, c.denominacion as denominacionCampeonato, d.nombres as nombresDelegado
        FROM equipo e
        INNER JOIN inscripcion_equipo ie ON e.idEquipo = ie.idEquipo
        INNER JOIN campeonato c ON ie.idCampeonato = c.idCampeonato
        INNER JOIN delegado d ON e.dniDelegado = d.dni
        WHERE e.dniDelegado = :dniDelegado
    """)
    fun obtenerEquiposInscritosPorDelegado(dniDelegado: String): Flow<List<EquipoInscritoInfo>>

    @Query("""
        SELECT e.*, c.idCampeonato as idCampeonato, c.denominacion as denominacionCampeonato, d.nombres as nombresDelegado
        FROM equipo e
        INNER JOIN inscripcion_equipo ie ON e.idEquipo = ie.idEquipo
        INNER JOIN campeonato c ON ie.idCampeonato = c.idCampeonato
        INNER JOIN delegado d ON e.dniDelegado = d.dni
        WHERE e.dniDelegado = :dniDelegado
    """)
    fun obtenerEquiposInscritosPorDelegadoList(dniDelegado: String): List<EquipoInscritoInfo>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertarUsuario(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuario_inscripcion")
    fun obtenerUsuarios(): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM usuario_inscripcion LIMIT 1")
    fun obtenerPrimerUsuario(): UsuarioEntity?
}
