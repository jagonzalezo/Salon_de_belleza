package com.glamourstyle.backend.dto.request

import com.glamourstyle.backend.model.EstadoCita
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.time.LocalTime

data class CitaAdminRequest(
    val idEstilista: Int? = null,
    val estado: EstadoCita? = null,
    @field:NotNull(message = "La fecha es obligatoria")
    val fecha: LocalDate? = null,
    @field:NotNull(message = "La hora es obligatoria")
    val hora: LocalTime? = null,
    val observaciones: String? = null
)