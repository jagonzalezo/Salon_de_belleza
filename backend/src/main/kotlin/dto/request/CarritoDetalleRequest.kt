package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class CarritoDetalleRequest(

    @field:NotNull(message = "El producto es obligatorio")
    @field:Positive(message = "El ID del producto debe ser válido")
    val idProducto: Int?,

    @field:NotNull(message = "La cantidad es obligatoria")
    @field:Positive(message = "La cantidad debe ser mayor que cero")
    val cantidad: Int?
)