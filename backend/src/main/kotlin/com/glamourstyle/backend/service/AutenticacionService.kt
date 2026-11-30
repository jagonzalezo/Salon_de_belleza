
package com.glamourstyle.backend.service

import com.glamourstyle.backend.dto.request.LoginRequest
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Service

@Service
class AutenticacionService(
    private val authenticationManager: AuthenticationManager
) {

    fun autenticar(request: LoginRequest): Authentication {

        val credenciales = UsernamePasswordAuthenticationToken(
            request.usuario,
            request.password
        )

        return authenticationManager.authenticate(credenciales)
    }
}