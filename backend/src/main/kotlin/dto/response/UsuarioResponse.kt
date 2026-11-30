package com.glamourstyle.backend.dto.response

data class UsuarioResponse(
    val idUsuario: Int,
    val idRol: Int,
    val nombreRol: String,
    val nombres: String,
    val apellidos: String,
    val email: String,
    val telefono: String?,
    val usuario: String,
    val estado: Boolean,
    val fotoPerfil: String?
)