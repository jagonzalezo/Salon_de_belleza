package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.request.ServicioRequest
import com.glamourstyle.backend.dto.response.ServicioResponse
import com.glamourstyle.backend.model.CategoriaServicio
import com.glamourstyle.backend.model.Servicio
import org.springframework.stereotype.Component

@Component
class ServicioMapper {

    fun toResponse(servicio: Servicio): ServicioResponse {
        val categoria = requireNotNull(servicio.categoria) {
            "El servicio no tiene una categoría asociada"
        }

        val idServicio = requireNotNull(servicio.idServicio) {
            "El servicio no tiene identificador"
        }

        val idCategoria = requireNotNull(categoria.idCategoria) {
            "La categoría no tiene identificador"
        }

        return ServicioResponse(
            idServicio = idServicio,
            idCategoria = idCategoria,
            nombreCategoria = categoria.nombre,
            nombre = servicio.nombre,
            descripcion = servicio.descripcion,
            precio = servicio.precio,
            duracionMinutos = servicio.duracionMinutos,
            estado = servicio.estado
        )
    }

    fun toEntity(
        request: ServicioRequest,
        categoria: CategoriaServicio
    ): Servicio {
        return Servicio(
            categoria = categoria,
            nombre = request.nombre,
            descripcion = request.descripcion,
            precio = request.precio!!,
            duracionMinutos = request.duracionMinutos!!,
            estado = request.estado
        )
    }
}