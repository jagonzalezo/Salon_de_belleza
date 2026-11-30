package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.Carrito
import com.glamourstyle.backend.model.EstadoCarrito
import com.glamourstyle.backend.repository.CarritoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CarritoService(
    private val carritoRepository: CarritoRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<Carrito> {
        return carritoRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Carrito? {
        return carritoRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun obtenerPorCliente(idCliente: Int): List<Carrito> {
        return carritoRepository.findByClienteIdUsuario(idCliente)
    }

    @Transactional(readOnly = true)
    fun obtenerCarritoActivo(idCliente: Int): Carrito? {
        return carritoRepository.findByClienteIdUsuarioAndEstado(
            idCliente,
            EstadoCarrito.ACTIVO
        )
    }

    @Transactional
    fun guardar(carrito: Carrito): Carrito {
        return carritoRepository.save(carrito)
    }

    @Transactional
    fun eliminar(id: Int) {
        carritoRepository.deleteById(id)
    }
}