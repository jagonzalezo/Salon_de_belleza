package com.glamourstyle.backend.dto.response

import java.math.BigDecimal

data class ProductoResponse(
    val idProducto: Int,
    val nombre: String,
    val descripcion: String?,
    val categoria: String,
    val precio: BigDecimal,
    val stock: Int,
    val imagen: String?,
    val estado: Boolean
)