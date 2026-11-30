package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.Rol
import org.springframework.data.jpa.repository.JpaRepository

interface RolRepository : JpaRepository<Rol, Int> {
    fun findByNombre(nombre: String): Rol?
}