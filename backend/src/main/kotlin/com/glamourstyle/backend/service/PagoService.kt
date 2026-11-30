package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.EstadoPago
import com.glamourstyle.backend.model.MetodoPago
import com.glamourstyle.backend.model.Pago
import com.glamourstyle.backend.repository.PagoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PagoService(
    private val pagoRepository: PagoRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<Pago> {
        return pagoRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Pago? {
        return pagoRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun obtenerPorPedido(idPedido: Int): List<Pago> {
        return pagoRepository.findByPedidoIdPedido(idPedido)
    }

    @Transactional(readOnly = true)
    fun obtenerPorEstado(estado: EstadoPago): List<Pago> {
        return pagoRepository.findByEstado(estado)
    }

    @Transactional(readOnly = true)
    fun obtenerPorMetodoPago(metodoPago: MetodoPago): List<Pago> {
        return pagoRepository.findByMetodoPago(metodoPago)
    }

    @Transactional
    fun guardar(pago: Pago): Pago {
        return pagoRepository.save(pago)
    }

    @Transactional
    fun eliminar(id: Int) {
        pagoRepository.deleteById(id)
    }
}