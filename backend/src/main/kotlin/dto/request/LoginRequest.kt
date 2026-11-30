
package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.NotBlank

data class LoginRequest(

    @field:NotBlank(message = "El usuario es obligatorio")
    val usuario: String,

    @field:NotBlank(message = "La contraseña es obligatoria")
    val password: String
)
