package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.request.LoginRequest
import com.glamourstyle.backend.dto.request.RegisterRequest
import com.glamourstyle.backend.model.Usuario
import com.glamourstyle.backend.repository.RolRepository
import com.glamourstyle.backend.repository.UsuarioRepository
import com.glamourstyle.backend.service.AutenticacionService
import com.glamourstyle.backend.service.JwtService
import com.glamourstyle.backend.service.UsuarioService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.AuthenticationException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*

@CrossOrigin(origins = ["http://localhost:5173"]) // Permite conexión desde Vite
@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val autenticacionService: AutenticacionService,
    private val jwtService: JwtService,
    private val usuarioService: UsuarioService,
    private val rolRepository: RolRepository,
    private val passwordEncoder: PasswordEncoder,
    private val usuarioRepository: UsuarioRepository
) {

    data class LoginResponse(
        val token: String,
        val rol: String,
        val idUsuario: Int,
        val usuario: String,
        val tipo: String = "Bearer",
        val expiracion: Long = 3600
    )

    data class ErrorResponse(
        val mensaje: String
    )

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody request: LoginRequest
    ): ResponseEntity<LoginResponse> {
        val authentication = autenticacionService.autenticar(request)
        val token = jwtService.generarToken(authentication)
        val rolUsuario = authentication.authorities.firstOrNull()?.authority ?: "CLIENTE"
        val usuario = usuarioRepository.findByUsuario(request.usuario)
            ?: throw IllegalStateException("Usuario autenticado no encontrado")

        return ResponseEntity.ok(
            LoginResponse(
                token = token,
                rol = rolUsuario,
                idUsuario = usuario.idUsuario ?: throw IllegalStateException("El usuario no tiene ID"),
                usuario = usuario.usuario
            )
        )
    }

    @PostMapping("/register")
    fun register(
        @Valid @RequestBody request: RegisterRequest
    ): ResponseEntity<Any> {
        val usuarioNormalizado = request.usuario.trim()
        val emailNormalizado = request.email.trim()

        if (usuarioRepository.existsByUsuario(usuarioNormalizado)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse("El nombre de usuario ya está registrado"))
        }

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse("El email ya está registrado"))
        }

        val rolCliente = rolRepository.findByNombre("CLIENTE")
            ?: throw IllegalStateException("No existe el rol CLIENTE en la base de datos")
        val passwordHash = passwordEncoder.encode(request.password).toString()

        val nuevoUsuario = Usuario(
            rol = rolCliente,
            nombres = request.nombres.trim(),
            apellidos = request.apellidos.trim(),
            email = emailNormalizado,
            telefono = request.telefono.trim(),
            usuario = usuarioNormalizado,
            passwordHash = passwordHash,
            estado = true
        )

        usuarioService.guardar(nuevoUsuario)

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapOf("mensaje" to "Usuario registrado correctamente"))
    }

    @ExceptionHandler(AuthenticationException::class)
    fun manejarErrorAutenticacion(
        exception: AuthenticationException
    ): ResponseEntity<ErrorResponse> {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse("Usuario o contraseña incorrectos"))
    }
}
