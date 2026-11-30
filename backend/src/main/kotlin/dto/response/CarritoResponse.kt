
package com.glamourstyle.backend.dto.response

import com.glamourstyle.backend.model.EstadoCarrito
import java.time.LocalDateTime

data class CarritoResponse(
    val idCarrito: Int,
    val idCliente: Int,
    val estado: EstadoCarrito,
    val fechaCreacion: LocalDateTime?,
    val fechaActualizacion: LocalDateTime?
)
