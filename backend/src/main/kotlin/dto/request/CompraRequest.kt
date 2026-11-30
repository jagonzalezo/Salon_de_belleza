package com.glamourstyle.backend.dto.request

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class CompraItemRequest(
    @field:NotNull(message = "El producto es obligatorio")
    @field:Positive(message = "El producto no es válido")
    val idProducto: Int?,

    @field:NotNull(message = "La cantidad es obligatoria")
    @field:Positive(message = "La cantidad debe ser mayor que cero")
    val cantidad: Int?
)

data class CompraRequest(
    @field:NotNull(message = "El cliente es obligatorio")
    @field:Positive(message = "El cliente no es válido")
    val idCliente: Int?,

    @field:NotBlank(message = "El método de pago es obligatorio")
    val metodoPago: String,

    @field:NotEmpty(message = "El carrito no puede estar vacío")
    @field:Valid
    val items: List<CompraItemRequest>
)
