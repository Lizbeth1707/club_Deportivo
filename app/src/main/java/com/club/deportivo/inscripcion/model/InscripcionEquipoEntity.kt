package com.club.deportivo.inscripcion.model

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "inscripcion_equipo",
    primaryKeys = ["idCampeonato", "idEquipo"],
    foreignKeys = [
        ForeignKey(
            entity = CampeonatoEntity::class,
            parentColumns = ["idCampeonato"],
            childColumns = ["idCampeonato"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EquipoEntity::class,
            parentColumns = ["idEquipo"],
            childColumns = ["idEquipo"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["idUsuario"],
            childColumns = ["registradoPor"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class InscripcionEquipoEntity(
    val idCampeonato: Int,
    val idEquipo: Int,
    val fechaInscripcion: Long,
    val registradoPor: Int
)
