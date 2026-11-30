
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.request.CompraRequest
import com.glamourstyle.backend.dto.response.PedidoResponse
import com.glamourstyle.backend.mapper.PedidoMapper
import com.glamourstyle.backend.service.PedidoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/pedidos")
class PedidoController(
    private val pedidoService: PedidoService,
    private val pedidoMapper: PedidoMapper
) {

    @GetMapping
    fun obtenerTodos(): List<PedidoResponse> {
        return pedidoService.obtenerTodos().map {
            pedidoMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<PedidoResponse> {

        val pedido = pedidoService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            pedidoMapper.toResponse(pedido)
        )
    }

    @GetMapping("/cliente/{idCliente}")
    fun obtenerPorCliente(
        @PathVariable idCliente: Int
    ): List<PedidoResponse> {
        return pedidoService.obtenerPorCliente(idCliente).map {
            pedidoMapper.toResponse(it)
        }
    }

    @PostMapping("/comprar")
    @PreAuthorize("hasRole('CLIENTE')")
    fun comprar(
        @Valid @RequestBody request: CompraRequest
    ): ResponseEntity<Any> {
        return try {
            val pago = pedidoService.crearCompra(request)
            val pedido = pago.pedido
                ?: return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(mapOf("mensaje" to "No se pudo generar el pedido"))
            ResponseEntity.status(HttpStatus.CREATED).body(
                mapOf(
                    "numeroPedido" to (pedido.idPedido ?: 0),
                    "numeroPago" to (pago.idPago ?: 0),
                    "referencia" to (pago.referencia ?: ""),
                    "total" to pedido.total,
                    "metodoPago" to pago.metodoPago.name
                )
            )
        } catch (ex: IllegalArgumentException) {
            ResponseEntity.badRequest().body(mapOf("mensaje" to ex.message))
        }
    }
}
