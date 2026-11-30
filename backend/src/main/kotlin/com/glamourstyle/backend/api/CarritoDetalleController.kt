
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.response.CarritoDetalleResponse
import com.glamourstyle.backend.mapper.CarritoDetalleMapper
import com.glamourstyle.backend.service.CarritoDetalleService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/carrito-detalles")
class CarritoDetalleController(
    private val detalleService: CarritoDetalleService,
    private val detalleMapper: CarritoDetalleMapper
) {

    @GetMapping
    fun obtenerTodos(): List<CarritoDetalleResponse> {
        return detalleService.obtenerTodos().map {
            detalleMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<CarritoDetalleResponse> {

        val detalle = detalleService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            detalleMapper.toResponse(detalle)
        )
    }

    @GetMapping("/carrito/{idCarrito}")
    fun obtenerPorCarrito(
        @PathVariable idCarrito: Int
    ): List<CarritoDetalleResponse> {
        return detalleService.obtenerPorCarrito(idCarrito).map {
            detalleMapper.toResponse(it)
        }
    }

    @GetMapping("/producto/{idProducto}")
    fun obtenerPorProducto(
        @PathVariable idProducto: Int
    ): List<CarritoDetalleResponse> {
        return detalleService.obtenerPorProducto(idProducto).map {
            detalleMapper.toResponse(it)
        }
    }
}
