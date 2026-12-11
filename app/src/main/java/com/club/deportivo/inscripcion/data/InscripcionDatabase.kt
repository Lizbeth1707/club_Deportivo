package com.club.deportivo.inscripcion.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.club.deportivo.inscripcion.model.CampeonatoEntity
import com.club.deportivo.inscripcion.model.DelegadoEntity
import com.club.deportivo.inscripcion.model.EquipoEntity
import com.club.deportivo.inscripcion.model.EstadoCampeonato
import com.club.deportivo.inscripcion.model.InscripcionEquipoEntity
import com.club.deportivo.inscripcion.model.UsuarioEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UsuarioEntity::class,
        DelegadoEntity::class,
        EquipoEntity::class,
        CampeonatoEntity::class,
        InscripcionEquipoEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(InscripcionTypeConverters::class)
abstract class InscripcionDatabase : RoomDatabase() {

    abstract fun inscripcionDao(): InscripcionDao

    companion object {
        @Volatile
        private var INSTANCE: InscripcionDatabase? = null

        @JvmStatic
        fun getDatabase(context: Context): InscripcionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InscripcionDatabase::class.java,
                    "inscripcion_equipo_db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedDatabase(database.inscripcionDao())
                                }
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedDatabase(database.inscripcionDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedDatabase(dao: InscripcionDao) {
            try {
                dao.insertarUsuario(UsuarioEntity(idUsuario = 1, email = "admin@club.pe"))
                dao.insertarDelegado(DelegadoEntity(dni = "12345678", nombres = "Carlos Delegado"))
                dao.insertarDelegado(DelegadoEntity(dni = "87654321", nombres = "Maria Delegada"))
                dao.insertarCampeonato(
                    CampeonatoEntity(
                        idCampeonato = 1,
                        denominacion = "Torneo Apertura 2026",
                        temporada = "2026-I",
                        anio = 2026,
                        fechaInicio = System.currentTimeMillis(),
                        fechaFin = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000,
                        estado = EstadoCampeonato.EN_CURSO
                    )
                )
                dao.insertarCampeonato(
                    CampeonatoEntity(
                        idCampeonato = 2,
                        denominacion = "Torneo Clausura 2026",
                        temporada = "2026-II",
                        anio = 2026,
                        fechaInicio = System.currentTimeMillis() + 100L * 24 * 60 * 60 * 1000,
                        fechaFin = System.currentTimeMillis() + 190L * 24 * 60 * 60 * 1000,
                        estado = EstadoCampeonato.PLANIFICADO
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
