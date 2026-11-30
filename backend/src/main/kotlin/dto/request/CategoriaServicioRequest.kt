package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CategoriaServicioRequest(

    @field:NotBlank(message = "El nombre de la categoría es obligatorio")
    @field:Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    val nombre: String,

    @field:Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
    val descripcion: String? = null,

    val estado: Boolean = true
)