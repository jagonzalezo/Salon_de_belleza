package com.glamourstyle.backend.security

import com.glamourstyle.backend.repository.UsuarioRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomUserDetailsService(
    private val usuarioRepository: UsuarioRepository
) : UserDetailsService {

    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {

        val usuario = usuarioRepository.findByUsuario(username)
            ?: throw UsernameNotFoundException(
                "Usuario no encontrado: $username"
            )

        val nombreRol = requireNotNull(usuario.rol?.nombre) {
            "El usuario no tiene un rol asignado"
        }
        val rolNormalizado = nombreRol.trim().uppercase().removePrefix("ROLE_")
        val autoridad = when (rolNormalizado) {
            "ADMIN", "ADMINISTRADOR" -> "ROLE_ADMIN"
            "ESTILISTA", "EMPLEADO" -> "ROLE_ESTILISTA"
            "CLIENTE" -> "ROLE_CLIENTE"
            else -> "ROLE_$rolNormalizado"
        }

        return User.withUsername(usuario.usuario)
            .password(usuario.passwordHash)
            .authorities(autoridad)
            .disabled(!usuario.estado)
            .build()
    }
}
