package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.CategoriaServicio
import org.springframework.data.jpa.repository.JpaRepository

interface CategoriaServicioRepository : JpaRepository<CategoriaServicio, Int> {

    fun findByNombre(nombre: String): CategoriaServicio?

    fun existsByNombre(nombre: String): Boolean
}