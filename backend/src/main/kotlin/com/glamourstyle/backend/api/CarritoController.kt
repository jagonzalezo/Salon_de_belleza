
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.response.CarritoResponse
import com.glamourstyle.backend.mapper.CarritoMapper
import com.glamourstyle.backend.service.CarritoService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/carritos")
class CarritoController(
    private val carritoService: CarritoService,
    private val carritoMapper: CarritoMapper
) {

    @GetMapping
    fun obtenerTodos(): List<CarritoResponse> {
        return carritoService.obtenerTodos().map {
            carritoMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<CarritoResponse> {

        val carrito = carritoService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            carritoMapper.toResponse(carrito)
        )
    }

    @GetMapping("/cliente/{idCliente}")
    fun obtenerPorCliente(
        @PathVariable idCliente: Int
    ): List<CarritoResponse> {
        return carritoService.obtenerPorCliente(idCliente).map {
            carritoMapper.toResponse(it)
        }
    }

    @GetMapping("/cliente/{idCliente}/activo")
    fun obtenerCarritoActivo(
        @PathVariable idCliente: Int
    ): ResponseEntity<CarritoResponse> {

        val carrito = carritoService.obtenerCarritoActivo(idCliente)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            carritoMapper.toResponse(carrito)
        )
    }
}
