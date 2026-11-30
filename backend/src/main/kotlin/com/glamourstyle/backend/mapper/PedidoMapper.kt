package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.response.PedidoResponse
import com.glamourstyle.backend.model.Pedido
import org.springframework.stereotype.Component

@Component
class PedidoMapper {

    fun toResponse(pedido: Pedido): PedidoResponse {

        val idPedido = requireNotNull(pedido.idPedido) {
            "El pedido no tiene identificador"
        }

        val cliente = requireNotNull(pedido.cliente) {
            "El pedido no tiene un cliente asociado"
        }

        val idCliente = requireNotNull(cliente.idUsuario) {
            "El cliente no tiene identificador"
        }

        val fechaPedido = requireNotNull(pedido.fechaPedido) {
            "El pedido no tiene fecha de registro"
        }

        return PedidoResponse(
            idPedido = idPedido,
            idCliente = idCliente,
            nombreCliente = "${cliente.nombres} ${cliente.apellidos}",
            fechaPedido = fechaPedido,
            subtotal = pedido.subtotal,
            impuesto = pedido.impuesto,
            total = pedido.total,
            estado = pedido.estado
        )
    }
}