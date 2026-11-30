package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.request.UsuarioRequest
import com.glamourstyle.backend.dto.response.UsuarioResponse
import com.glamourstyle.backend.model.Rol
import com.glamourstyle.backend.model.Usuario
import org.springframework.stereotype.Component

@Component
class UsuarioMapper {

    fun toResponse(usuario: Usuario): UsuarioResponse {
        val rol = requireNotNull(usuario.rol) {
            "El usuario no tiene un rol asociado"
        }

        val idUsuario = requireNotNull(usuario.idUsuario) {
            "El usuario no tiene identificador"
        }

        val idRol = requireNotNull(rol.idRol) {
            "El rol no tiene identificador"
        }

        val nombreRol = requireNotNull(rol.nombre) {
            "El rol no tiene nombre"
        }

        return UsuarioResponse(
            idUsuario = idUsuario,
            idRol = idRol,
            nombreRol = nombreRol,
            nombres = usuario.nombres,
            apellidos = usuario.apellidos,
            email = usuario.email,
            telefono = usuario.telefono,
            usuario = usuario.usuario,
            estado = usuario.estado,
            fotoPerfil = usuario.fotoPerfil
        )
    }

    fun toEntity(
        request: UsuarioRequest,
        rol: Rol,
        passwordHash: String
    ): Usuario {
        return Usuario(
            rol = rol,
            nombres = request.nombres,
            apellidos = request.apellidos,
            email = request.email,
            telefono = request.telefono,
            usuario = request.usuario,
            passwordHash = passwordHash,
            estado = true
        )
    }
}