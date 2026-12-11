package com.club.deportivo.inscripcion.data

import androidx.room.TypeConverter
import com.club.deportivo.inscripcion.model.EstadoCampeonato
import com.club.deportivo.inscripcion.model.EstadoEquipo

class InscripcionTypeConverters {
    @TypeConverter
    fun fromEstadoEquipo(value: EstadoEquipo): String = value.name

    @TypeConverter
    fun toEstadoEquipo(value: String): EstadoEquipo = EstadoEquipo.valueOf(value)

    @TypeConverter
    fun fromEstadoCampeonato(value: EstadoCampeonato): String = value.name

    @TypeConverter
    fun toEstadoCampeonato(value: String): EstadoCampeonato = EstadoCampeonato.valueOf(value)
}
