package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.EstadoPago
import com.glamourstyle.backend.model.Pago
import com.glamourstyle.backend.model.MetodoPago
import org.springframework.data.jpa.repository.JpaRepository

interface PagoRepository : JpaRepository<Pago, Int> {

    fun findByPedidoIdPedido(idPedido: Int): List<Pago>

    fun findByEstado(estado: EstadoPago): List<Pago>

    fun findByMetodoPago(metodoPago: MetodoPago): List<Pago>
}