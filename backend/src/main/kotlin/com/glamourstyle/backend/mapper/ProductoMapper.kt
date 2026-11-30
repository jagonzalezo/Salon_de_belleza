package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.request.ProductoRequest
import com.glamourstyle.backend.dto.response.ProductoResponse
import com.glamourstyle.backend.model.Producto
import org.springframework.stereotype.Component

@Component
class ProductoMapper {

    fun toResponse(producto: Producto): ProductoResponse {
        val idProducto = requireNotNull(producto.idProducto) {
            "El producto no tiene identificador"
        }

        return ProductoResponse(
            idProducto = idProducto,
            nombre = producto.nombre,
            descripcion = producto.descripcion,
            categoria = producto.categoria,
            precio = producto.precio,
            stock = producto.stock,
            imagen = producto.imagen,
            estado = producto.estado
        )
    }

    fun toEntity(request: ProductoRequest): Producto {
        return Producto(
            nombre = request.nombre,
            descripcion = request.descripcion,
            categoria = request.categoria,
            precio = request.precio!!,
            stock = request.stock!!,
            imagen = request.imagen,
            estado = request.estado
        )
    }
}