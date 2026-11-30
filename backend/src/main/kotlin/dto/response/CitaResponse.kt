package com.glamourstyle.backend.dto.response

import com.glamourstyle.backend.model.EstadoCita
import java.time.LocalDate
import java.time.LocalTime

data class CitaResponse(
    val idCita: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val idEstilista: Int?,
    val nombreEstilista: String?,
    val idServicio: Int,
    val nombreServicio: String,
    val fecha: LocalDate,
    val hora: LocalTime,
    val estado: EstadoCita,
    val observaciones: String?,
    val fotoCliente: String?,
    val fotoEstilista: String?
)