package com.glamourstyle.backend.dto.response

import com.glamourstyle.backend.model.EstadoPago
import com.glamourstyle.backend.model.MetodoPago
import java.math.BigDecimal
import java.time.LocalDateTime

data class PagoResponse(
    val idPago: Int,
    val idPedido: Int,
    val metodoPago: MetodoPago,
    val monto: BigDecimal,
    val estado: EstadoPago,
    val referencia: String?,
    val fechaPago: LocalDateTime
)