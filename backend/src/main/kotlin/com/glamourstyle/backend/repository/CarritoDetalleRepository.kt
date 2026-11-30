package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.CarritoDetalle
import org.springframework.data.jpa.repository.JpaRepository

interface CarritoDetalleRepository : JpaRepository<CarritoDetalle, Int> {

    fun findByCarritoIdCarrito(idCarrito: Int): List<CarritoDetalle>

    fun findByProductoIdProducto(idProducto: Int): List<CarritoDetalle>

    fun findByCarritoIdCarritoAndProductoIdProducto(
        idCarrito: Int,
        idProducto: Int
    ): CarritoDetalle?
}