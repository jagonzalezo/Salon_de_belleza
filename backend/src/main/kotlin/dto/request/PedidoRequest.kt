package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class PedidoRequest(

    @field:NotNull(message = "El cliente es obligatorio")
    @field:Positive(message = "El ID del cliente debe ser válido")
    val idCliente: Int?
)