package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.Servicio
import org.springframework.data.jpa.repository.JpaRepository

interface ServicioRepository : JpaRepository<Servicio, Int> {

    fun findByNombre(nombre: String): Servicio?

    fun findByCategoriaIdCategoria(idCategoria: Int): List<Servicio>

    fun findByEstado(estado: Boolean): List<Servicio>
}