package com.glamourstyle.backend.dto.response

data class CategoriaServicioResponse(
    val idCategoria: Int,
    val nombre: String,
    val descripcion: String?,
    val estado: Boolean
)