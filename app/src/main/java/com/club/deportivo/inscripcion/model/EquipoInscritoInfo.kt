package com.club.deportivo.inscripcion.model

import androidx.room.Embedded

data class EquipoInscritoInfo(
    @Embedded val equipo: EquipoEntity,
    val idCampeonato: Int,
    val denominacionCampeonato: String,
    val nombresDelegado: String
)
