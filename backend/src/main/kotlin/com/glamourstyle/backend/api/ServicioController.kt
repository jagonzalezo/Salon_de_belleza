
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.response.ServicioResponse
import com.glamourstyle.backend.service.ServicioService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/servicios")
class ServicioController(
    private val servicioService: ServicioService
) {

    @GetMapping
    fun obtenerTodos(): List<ServicioResponse> {
        return servicioService.obtenerTodos()
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<ServicioResponse> {

        val servicio = servicioService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(servicio)
    }

    @GetMapping("/categoria/{idCategoria}")
    fun obtenerPorCategoria(
        @PathVariable idCategoria: Int
    ): List<ServicioResponse> {
        return servicioService.obtenerPorCategoria(idCategoria)
    }
}
