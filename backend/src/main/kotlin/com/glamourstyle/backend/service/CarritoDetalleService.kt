package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.CarritoDetalle
import com.glamourstyle.backend.repository.CarritoDetalleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CarritoDetalleService(
    private val detalleRepository: CarritoDetalleRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<CarritoDetalle> {
        return detalleRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): CarritoDetalle? {
        return detalleRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun obtenerPorCarrito(idCarrito: Int): List<CarritoDetalle> {
        return detalleRepository.findByCarritoIdCarrito(idCarrito)
    }

    @Transactional(readOnly = true)
    fun obtenerPorProducto(idProducto: Int): List<CarritoDetalle> {
        return detalleRepository.findByProductoIdProducto(idProducto)
    }

    @Transactional
    fun guardar(detalle: CarritoDetalle): CarritoDetalle {
        return detalleRepository.save(detalle)
    }

    @Transactional
    fun eliminar(id: Int) {
        detalleRepository.deleteById(id)
    }
}