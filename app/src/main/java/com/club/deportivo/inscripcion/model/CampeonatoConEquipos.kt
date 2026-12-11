package com.club.deportivo.inscripcion.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class CampeonatoConEquipos(
    @Embedded
    val campeonato: CampeonatoEntity,
    @Relation(
        parentColumn = "idCampeonato",
        entityColumn = "idEquipo",
        associateBy = Junction(InscripcionEquipoEntity::class)
    )
    val equipos: List<EquipoEntity>
)
