package com.glamourstyle.backend.dto.request

import com.glamourstyle.backend.model.MetodoPago
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class PagoRequest(

    @field:NotNull(message = "El pedido es obligatorio")
    @field:Positive(message = "El ID del pedido debe ser válido")
    val idPedido: Int?,

    @field:NotNull(message = "El método de pago es obligatorio")
    val metodoPago: MetodoPago?
)