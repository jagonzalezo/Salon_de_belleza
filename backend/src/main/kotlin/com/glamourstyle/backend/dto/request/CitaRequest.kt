package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalTime

data class CitaRequest(
    @field:NotNull(message = "El cliente es obligatorio")
    val idCliente: Int?,

    @field:NotNull(message = "El servicio es obligatorio")
    val idServicio: Int?,

    @field:NotNull(message = "La fecha es obligatoria")
    val fecha: LocalDate?,

    @field:NotNull(message = "La hora es obligatoria")
    val hora: LocalTime?,

    val observaciones: String? = null
)