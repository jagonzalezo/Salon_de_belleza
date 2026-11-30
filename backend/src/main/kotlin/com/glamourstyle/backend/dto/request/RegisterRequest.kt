package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank(message = "Los nombres son obligatorios")
    val nombres: String,

    @field:NotBlank(message = "Los apellidos son obligatorios")
    val apellidos: String,

    @field:NotBlank(message = "El email es obligatorio")
    @field:Email(message = "El email no es válido")
    val email: String,

    @field:NotBlank(message = "El teléfono es obligatorio")
    val telefono: String,

    @field:NotBlank(message = "El usuario es obligatorio")
    @field:Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
    val usuario: String,

    @field:NotBlank(message = "La contraseña es obligatoria")
    @field:Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    val password: String
)