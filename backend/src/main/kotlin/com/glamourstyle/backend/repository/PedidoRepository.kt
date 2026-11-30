package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.EstadoPedido
import com.glamourstyle.backend.model.Pedido
import org.springframework.data.jpa.repository.JpaRepository

interface PedidoRepository : JpaRepository<Pedido, Int> {

    fun findByClienteIdUsuario(idCliente: Int): List<Pedido>

    fun findByEstado(estado: EstadoPedido): List<Pedido>

    fun findByClienteIdUsuarioAndEstado(
        idCliente: Int,
        estado: EstadoPedido
    ): List<Pedido>
}