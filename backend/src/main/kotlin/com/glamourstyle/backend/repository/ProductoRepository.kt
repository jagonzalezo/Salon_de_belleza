package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.Producto
import org.springframework.data.jpa.repository.JpaRepository

interface ProductoRepository : JpaRepository<Producto, Int> {

    fun findByNombreContainingIgnoreCase(nombre: String): List<Producto>

    fun findByCategoria(categoria: String): List<Producto>

    fun findByEstado(estado: Boolean): List<Producto>

    fun findByStockGreaterThan(stock: Int): List<Producto>
}