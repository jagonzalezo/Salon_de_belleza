package com.glamourstyle.backend.dto.response

import java.math.BigDecimal

data class CarritoDetalleResponse(
    val idDetalle: Int,
    val idProducto: Int,
    val nombreProducto: String,
    val imagen: String?,
    val cantidad: Int,
    val precioUnitario: BigDecimal,
    val subtotal: BigDecimal
)