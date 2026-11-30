package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.request.CarritoDetalleRequest
import com.glamourstyle.backend.dto.response.CarritoDetalleResponse
import com.glamourstyle.backend.model.Carrito
import com.glamourstyle.backend.model.CarritoDetalle
import com.glamourstyle.backend.model.Producto
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class CarritoDetalleMapper {

    fun toResponse(
        detalle: CarritoDetalle
    ): CarritoDetalleResponse {

        val idDetalle = requireNotNull(detalle.idDetalle) {
            "El detalle del carrito no tiene identificador"
        }

        val producto = requireNotNull(detalle.producto) {
            "El detalle del carrito no tiene un producto asociado"
        }

        val idProducto = requireNotNull(producto.idProducto) {
            "El producto no tiene identificador"
        }

        val subtotal = detalle.precioUnitario.multiply(
            BigDecimal.valueOf(detalle.cantidad.toLong())
        )

        return CarritoDetalleResponse(
            idDetalle = idDetalle,
            idProducto = idProducto,
            nombreProducto = producto.nombre,
            imagen = producto.imagen,
            cantidad = detalle.cantidad,
            precioUnitario = detalle.precioUnitario,
            subtotal = subtotal
        )
    }

    fun toEntity(
        request: CarritoDetalleRequest,
        carrito: Carrito,
        producto: Producto
    ): CarritoDetalle {

        return CarritoDetalle(
            carrito = carrito,
            producto = producto,
            cantidad = requireNotNull(request.cantidad) {
                "La cantidad es obligatoria"
            },
            precioUnitario = producto.precio
        )
    }
}