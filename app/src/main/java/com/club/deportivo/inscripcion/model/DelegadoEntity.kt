package com.club.deportivo.inscripcion.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "delegado")
data class DelegadoEntity(
    @PrimaryKey
    val dni: String,
    val nombres: String
)
