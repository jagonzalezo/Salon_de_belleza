package com.glamourstyle.backend.dto.response

import com.glamourstyle.backend.model.EstadoPedido
import java.math.BigDecimal
import java.time.LocalDateTime

data class PedidoResponse(
    val idPedido: Int,
    val idCliente: Int,
    val nombreCliente: String,
    val fechaPedido: LocalDateTime,
    val subtotal: BigDecimal,
    val impuesto: BigDecimal,
    val total: BigDecimal,
    val estado: EstadoPedido
)