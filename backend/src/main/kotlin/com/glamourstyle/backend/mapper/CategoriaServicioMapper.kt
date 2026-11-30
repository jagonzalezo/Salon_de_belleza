package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.request.CategoriaServicioRequest
import com.glamourstyle.backend.dto.response.CategoriaServicioResponse
import com.glamourstyle.backend.model.CategoriaServicio
import org.springframework.stereotype.Component

@Component
class CategoriaServicioMapper {

    fun toResponse(
        categoria: CategoriaServicio
    ): CategoriaServicioResponse {

        val idCategoria = requireNotNull(categoria.idCategoria) {
            "La categoría no tiene identificador"
        }

        return CategoriaServicioResponse(
            idCategoria = idCategoria,
            nombre = categoria.nombre,
            descripcion = categoria.descripcion,
            estado = categoria.estado
        )
    }

    fun toEntity(
        request: CategoriaServicioRequest
    ): CategoriaServicio {
        return CategoriaServicio(
            nombre = request.nombre,
            descripcion = request.descripcion,
            estado = request.estado
        )
    }
}