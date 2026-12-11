package com.club.deportivo.inscripcion.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "equipo",
    foreignKeys = [
        ForeignKey(
            entity = DelegadoEntity::class,
            parentColumns = ["dni"],
            childColumns = ["dniDelegado"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["dniDelegado"], unique = true)]
)
data class EquipoEntity(
    @PrimaryKey(autoGenerate = true)
    val idEquipo: Int = 0,
    val dniDelegado: String,
    val nombre: String,
    val logotipoUrl: String,
    val estado: EstadoEquipo = EstadoEquipo.ACTIVO
)
