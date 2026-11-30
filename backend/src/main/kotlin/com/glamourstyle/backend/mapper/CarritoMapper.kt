
package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.response.CarritoResponse
import com.glamourstyle.backend.model.Carrito
import org.springframework.stereotype.Component

@Component
class CarritoMapper {

    fun toResponse(carrito: Carrito): CarritoResponse {
        return CarritoResponse(
            idCarrito = requireNotNull(carrito.idCarrito),
            idCliente = requireNotNull(carrito.cliente?.idUsuario),
            estado = carrito.estado,
            fechaCreacion = carrito.fechaCreacion,
            fechaActualizacion = carrito.fechaActualizacion
        )
    }
}
