package com.glamourstyle.backend.dto.response

import java.math.BigDecimal

data class ServicioResponse(
    val idServicio: Int,
    val idCategoria: Int,
    val nombreCategoria: String,
    val nombre: String,
    val descripcion: String?,
    val precio: BigDecimal,
    val duracionMinutos: Int,
    val estado: Boolean
)