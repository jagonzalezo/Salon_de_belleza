package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.request.ProductoRequest
import com.glamourstyle.backend.dto.response.ProductoResponse
import com.glamourstyle.backend.mapper.ProductoMapper
import com.glamourstyle.backend.service.ProductoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/productos")
class ProductoController(
    private val productoService: ProductoService,
    private val productoMapper: ProductoMapper
) {

    @GetMapping
    fun obtenerTodos(): List<ProductoResponse> {
        return productoService.obtenerTodos().map {
            productoMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<ProductoResponse> {

        val producto = productoService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            productoMapper.toResponse(producto)
        )
    }

    @GetMapping("/buscar")
    fun buscarPorNombre(
        @RequestParam nombre: String
    ): List<ProductoResponse> {
        return productoService.buscarPorNombre(nombre).map {
            productoMapper.toResponse(it)
        }
    }

    @GetMapping("/categoria/{categoria}")
    fun obtenerPorCategoria(
        @PathVariable categoria: String
    ): List<ProductoResponse> {
        return productoService.obtenerPorCategoria(categoria).map {
            productoMapper.toResponse(it)
        }
    }

    @GetMapping("/disponibles")
    fun obtenerConExistencias(): List<ProductoResponse> {
        return productoService.obtenerConExistencias().map {
            productoMapper.toResponse(it)
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun crearProducto(
        @Valid @RequestBody request: ProductoRequest
    ): ResponseEntity<ProductoResponse> {
        val producto = productoMapper.toEntity(request)
        val guardado = productoService.guardar(producto)

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(productoMapper.toResponse(guardado))
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun actualizarProducto(
        @PathVariable id: Int,
        @Valid @RequestBody request: ProductoRequest
    ): ResponseEntity<Any> {
        val productoExistente = productoService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        productoExistente.nombre = request.nombre.trim()
        productoExistente.descripcion = request.descripcion?.trim().takeUnless { it.isNullOrBlank() }
        productoExistente.categoria = request.categoria.trim()
        productoExistente.precio = request.precio ?: BigDecimal.ZERO
        productoExistente.stock = request.stock ?: 0
        productoExistente.imagen = request.imagen?.trim().takeUnless { it.isNullOrBlank() }
        productoExistente.estado = request.estado

        return ResponseEntity.ok(
            productoMapper.toResponse(productoService.guardar(productoExistente))
        )
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun eliminarProducto(@PathVariable id: Int): ResponseEntity<Void> {
        val productoExistente = productoService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        productoService.eliminar(productoExistente.idProducto ?: id)
        return ResponseEntity.noContent().build()
    }
}