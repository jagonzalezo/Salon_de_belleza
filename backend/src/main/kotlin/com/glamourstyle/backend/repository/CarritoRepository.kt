package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.Carrito
import com.glamourstyle.backend.model.EstadoCarrito
import org.springframework.data.jpa.repository.JpaRepository

interface CarritoRepository : JpaRepository<Carrito, Int> {

    fun findByClienteIdUsuario(idCliente: Int): List<Carrito>

    fun findByClienteIdUsuarioAndEstado(
        idCliente: Int,
        estado: EstadoCarrito
    ): Carrito?

    fun findByEstado(estado: EstadoCarrito): List<Carrito>
}