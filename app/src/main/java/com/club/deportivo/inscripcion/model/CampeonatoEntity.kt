package com.club.deportivo.inscripcion.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campeonato")
data class CampeonatoEntity(
    @PrimaryKey(autoGenerate = true)
    val idCampeonato: Int = 0,
    val denominacion: String,
    val temporada: String,
    val anio: Int,
    val fechaInicio: Long,
    val fechaFin: Long,
    val puntosVictoria: Int = 3,
    val puntosEmpate: Int = 1,
    val estado: EstadoCampeonato = EstadoCampeonato.PLANIFICADO
)
