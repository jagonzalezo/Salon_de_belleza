package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.Usuario
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.Optional

interface UsuarioRepository : JpaRepository<Usuario, Int> {

    @EntityGraph(attributePaths = ["rol"])
    override fun findAll(): List<Usuario>

    @EntityGraph(attributePaths = ["rol"])
    override fun findById(id: Int): Optional<Usuario>

    fun findByEmail(email: String): Usuario?

    fun findByUsuario(usuario: String): Usuario?

    fun existsByEmail(email: String): Boolean

    fun existsByUsuario(usuario: String): Boolean

    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.estado = true AND UPPER(u.rol.nombre) IN ('ADMIN', 'ADMINISTRADOR')")
    fun contarAdministradoresActivos(): Long
}