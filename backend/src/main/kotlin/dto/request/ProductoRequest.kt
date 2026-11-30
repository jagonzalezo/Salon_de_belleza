package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class ProductoRequest(

    @field:NotBlank(message = "El nombre del producto es obligatorio")
    @field:Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    val nombre: String,

    @field:Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    val descripcion: String? = null,

    @field:NotBlank(message = "La categoría es obligatoria")
    @field:Size(max = 100, message = "La categoría no puede superar los 100 caracteres")
    val categoria: String,

    @field:NotNull(message = "El precio es obligatorio")
    @field:DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    val precio: BigDecimal?,

    @field:NotNull(message = "El stock es obligatorio")
    @field:Min(value = 0, message = "El stock no puede ser negativo")
    val stock: Int?,

    @field:Size(max = 255, message = "La ruta de imagen no puede superar los 255 caracteres")
    val imagen: String? = null,

    val estado: Boolean = true
)