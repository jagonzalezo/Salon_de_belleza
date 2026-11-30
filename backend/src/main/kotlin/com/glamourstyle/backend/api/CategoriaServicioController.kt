package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.response.CategoriaServicioResponse
import com.glamourstyle.backend.mapper.CategoriaServicioMapper
import com.glamourstyle.backend.service.CategoriaServicioService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/categorias")
class CategoriaServicioController(
    private val categoriaService: CategoriaServicioService,
    private val categoriaMapper: CategoriaServicioMapper
) {

    @GetMapping
    fun obtenerTodas(): List<CategoriaServicioResponse> {
        return categoriaService.obtenerTodas().map {
            categoriaMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<CategoriaServicioResponse> {

        val categoria = categoriaService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            categoriaMapper.toResponse(categoria)
        )
    }
}