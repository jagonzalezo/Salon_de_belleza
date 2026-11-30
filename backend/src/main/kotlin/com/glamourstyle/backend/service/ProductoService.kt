package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.Producto
import com.glamourstyle.backend.repository.ProductoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProductoService(
    private val productoRepository: ProductoRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<Producto> {
        return productoRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Producto? {
        return productoRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun buscarPorNombre(nombre: String): List<Producto> {
        return productoRepository.findByNombreContainingIgnoreCase(nombre)
    }

    @Transactional(readOnly = true)
    fun obtenerPorCategoria(categoria: String): List<Producto> {
        return productoRepository.findByCategoria(categoria)
    }

    @Transactional(readOnly = true)
    fun obtenerPorEstado(estado: Boolean): List<Producto> {
        return productoRepository.findByEstado(estado)
    }

    @Transactional(readOnly = true)
    fun obtenerConExistencias(): List<Producto> {
        return productoRepository.findByStockGreaterThan(0)
    }

    @Transactional
    fun guardar(producto: Producto): Producto {
        return productoRepository.save(producto)
    }

    @Transactional
    fun eliminar(id: Int) {
        productoRepository.deleteById(id)
    }
}