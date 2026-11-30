package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class ServicioRequest(

    @field:NotNull(message = "La categoría es obligatoria")
    val idCategoria: Int?,

    @field:NotBlank(message = "El nombre del servicio es obligatorio")
    @field:Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    val nombre: String,

    @field:Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
    val descripcion: String? = null,

    @field:NotNull(message = "El precio es obligatorio")
    @field:DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    val precio: BigDecimal?,

    @field:NotNull(message = "La duración es obligatoria")
    @field:Min(value = 1, message = "La duración debe ser de al menos un minuto")
    val duracionMinutos: Int?,

    val estado: Boolean = true
)