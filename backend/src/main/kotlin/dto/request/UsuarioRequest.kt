package com.glamourstyle.backend.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class UsuarioRequest(

    @field:NotNull(message = "El rol es obligatorio")
    val idRol: Int?,

    @field:NotBlank(message = "Los nombres son obligatorios")
    @field:Size(max = 100)
    val nombres: String,

    @field:NotBlank(message = "Los apellidos son obligatorios")
    @field:Size(max = 100)
    val apellidos: String,

    @field:NotBlank(message = "El correo electrónico es obligatorio")
    @field:Email(message = "El correo electrónico no es válido")
    @field:Size(max = 150)
    val email: String,

    @field:Size(max = 20)
    val telefono: String? = null,

    @field:NotBlank(message = "El nombre de usuario es obligatorio")
    @field:Size(max = 50)
    val usuario: String,

    @field:Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    val password: String? = null,

    val fotoPerfil: String? = null
)