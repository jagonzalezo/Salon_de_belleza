
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.request.UsuarioRequest
import com.glamourstyle.backend.dto.response.UsuarioResponse
import com.glamourstyle.backend.mapper.UsuarioMapper
import com.glamourstyle.backend.repository.RolRepository
import com.glamourstyle.backend.service.UsuarioService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import org.springframework.dao.DataIntegrityViolationException

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(
    private val usuarioService: UsuarioService,
    private val usuarioMapper: UsuarioMapper,
    private val rolRepository: RolRepository,
    private val passwordEncoder: PasswordEncoder
) {

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun obtenerTodos(): List<UsuarioResponse> {
        return usuarioService.obtenerTodos().map {
            usuarioMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<UsuarioResponse> {

        val usuario = usuarioService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            usuarioMapper.toResponse(usuario)
        )
    }

    @PatchMapping("/{id}/foto")
    @PreAuthorize("hasAnyRole('ADMIN', 'ESTILISTA', 'CLIENTE')")
    fun actualizarFoto(
        @PathVariable id: Int,
        @RequestBody request: Map<String, String?>,
        authentication: Authentication
    ): ResponseEntity<Any> {
        val usuario = usuarioService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        val esAdministrador = authentication.authorities.any { it.authority == "ROLE_ADMIN" }
        if (!esAdministrador && usuario.usuario != authentication.name) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("mensaje" to "Solo puedes cambiar tu propia foto"))
        }

        usuario.fotoPerfil = request["fotoPerfil"]?.trim()?.ifBlank { null }
        try {
            usuarioService.guardar(usuario)
        } catch (_: DataIntegrityViolationException) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(mapOf("mensaje" to "La base de datos rechazó la foto. Verifica que usuarios.foto_perfil sea LONGTEXT y ejecuta la migración correspondiente."))
        }

        return ResponseEntity.ok(usuarioMapper.toResponse(usuario))
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun crearUsuario(
        @Valid @RequestBody request: UsuarioRequest
    ): ResponseEntity<Any> {
        val usuarioNormalizado = request.usuario.trim()
        val emailNormalizado = request.email.trim()

        if (request.password.isNullOrBlank() || request.password.length < 8) {
            return ResponseEntity.badRequest().body(mapOf("mensaje" to "La contraseña es obligatoria y debe tener al menos 8 caracteres"))
        }

        if (usuarioService.existeUsuario(usuarioNormalizado)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "El nombre de usuario ya está registrado"))
        }

        if (usuarioService.existeEmail(emailNormalizado)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "El email ya está registrado"))
        }

        val rol = rolRepository.findById(request.idRol ?: -1)
            .orElse(null)
            ?: return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(mapOf("mensaje" to "El rol seleccionado no existe"))

        val passwordHash = request.password?.let { passwordEncoder.encode(it) }
            ?: throw IllegalStateException("La contraseña es obligatoria")

        val usuario = usuarioMapper.toEntity(
            request = request.copy(
                usuario = usuarioNormalizado,
                email = emailNormalizado,
                nombres = request.nombres.trim(),
                apellidos = request.apellidos.trim(),
                telefono = request.telefono?.trim()
            ),
            rol = rol,
            passwordHash = passwordHash
        )

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(usuarioMapper.toResponse(usuarioService.guardar(usuario)))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    fun actualizarUsuario(
        @PathVariable id: Int,
        @Valid @RequestBody request: UsuarioRequest
    ): ResponseEntity<Any> {
        val usuarioExistente = usuarioService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        val rol = rolRepository.findById(request.idRol ?: -1)
            .orElse(null)
            ?: return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(mapOf("mensaje" to "El rol seleccionado no existe"))

        val emailNormalizado = request.email.trim()
        val usuarioNormalizado = request.usuario.trim()

        if (usuarioService.existeEmail(emailNormalizado) && usuarioExistente.email != emailNormalizado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "El email ya está registrado"))
        }

        if (usuarioService.existeUsuario(usuarioNormalizado) && usuarioExistente.usuario != usuarioNormalizado) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "El nombre de usuario ya está registrado"))
        }

        usuarioExistente.rol = rol
        usuarioExistente.nombres = request.nombres.trim()
        usuarioExistente.apellidos = request.apellidos.trim()
        usuarioExistente.email = emailNormalizado
        usuarioExistente.telefono = request.telefono?.trim().takeUnless { it.isNullOrBlank() }
        usuarioExistente.usuario = usuarioNormalizado
        if (request.fotoPerfil != null) {
            usuarioExistente.fotoPerfil = request.fotoPerfil.trim().ifBlank { null }
        }

        if (!request.password.isNullOrBlank()) {
            usuarioExistente.passwordHash = request.password?.let { passwordEncoder.encode(it) }
                ?: usuarioExistente.passwordHash
        }

        return ResponseEntity.ok(
            usuarioMapper.toResponse(usuarioService.guardar(usuarioExistente))
        )
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun eliminarUsuario(
        @PathVariable id: Int,
        authentication: Authentication
    ): ResponseEntity<Any> {
        val usuarioExistente = usuarioService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        if (usuarioExistente.usuario == authentication.name) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "No puedes eliminar la cuenta con la que iniciaste sesión."))
        }

        val rolNombre = usuarioExistente.rol?.nombre?.trim()?.uppercase()
        if (rolNombre in setOf("ADMIN", "ADMINISTRADOR") && usuarioService.contarAdministradoresActivos() <= 1) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "No se puede eliminar al último administrador activo."))
        }

        return try {
            usuarioService.eliminar(usuarioExistente.idUsuario ?: id)
            ResponseEntity.noContent().build()
        } catch (_: DataIntegrityViolationException) {
            ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "No se puede eliminar este usuario porque tiene citas u otros registros asociados."))
        }
    }
}
