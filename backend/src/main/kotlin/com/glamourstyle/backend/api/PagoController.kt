
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.response.PagoResponse
import com.glamourstyle.backend.mapper.PagoMapper
import com.glamourstyle.backend.service.PagoService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/pagos")
class PagoController(
    private val pagoService: PagoService,
    private val pagoMapper: PagoMapper
) {

    @GetMapping
    fun obtenerTodos(): List<PagoResponse> {
        return pagoService.obtenerTodos().map {
            pagoMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<PagoResponse> {

        val pago = pagoService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            pagoMapper.toResponse(pago)
        )
    }

    @GetMapping("/pedido/{idPedido}")
    fun obtenerPorPedido(
        @PathVariable idPedido: Int
    ): List<PagoResponse> {
        return pagoService.obtenerPorPedido(idPedido).map {
            pagoMapper.toResponse(it)
        }
    }
}
