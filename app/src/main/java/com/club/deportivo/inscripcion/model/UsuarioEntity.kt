package com.club.deportivo.inscripcion.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario_inscripcion")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val idUsuario: Int = 0,
    val email: String
)
