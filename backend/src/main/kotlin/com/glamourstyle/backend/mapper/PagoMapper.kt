package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.response.PagoResponse
import com.glamourstyle.backend.model.Pago
import org.springframework.stereotype.Component

@Component
class PagoMapper {

    fun toResponse(pago: Pago): PagoResponse {

        val idPago = requireNotNull(pago.idPago) {
            "El pago no tiene identificador"
        }

        val pedido = requireNotNull(pago.pedido) {
            "El pago no tiene un pedido asociado"
        }

        val idPedido = requireNotNull(pedido.idPedido) {
            "El pedido no tiene identificador"
        }

        val fechaPago = requireNotNull(pago.fechaPago) {
            "El pago no tiene fecha de registro"
        }

        return PagoResponse(
            idPago = idPago,
            idPedido = idPedido,
            metodoPago = pago.metodoPago,
            monto = pago.monto,
            estado = pago.estado,
            referencia = pago.referencia,
            fechaPago = fechaPago
        )
    }
}