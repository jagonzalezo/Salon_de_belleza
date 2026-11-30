package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.EstadoPedido
import com.glamourstyle.backend.model.EstadoPago
import com.glamourstyle.backend.model.MetodoPago
import com.glamourstyle.backend.model.Pedido
import com.glamourstyle.backend.model.Pago
import com.glamourstyle.backend.dto.request.CompraRequest
import com.glamourstyle.backend.repository.PagoRepository
import com.glamourstyle.backend.repository.PedidoRepository
import com.glamourstyle.backend.repository.ProductoRepository
import com.glamourstyle.backend.repository.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
class PedidoService(
    private val pedidoRepository: PedidoRepository,
    private val pagoRepository: PagoRepository,
    private val productoRepository: ProductoRepository,
    private val usuarioRepository: UsuarioRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<Pedido> {
        return pedidoRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Pedido? {
        return pedidoRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun obtenerPorCliente(idCliente: Int): List<Pedido> {
        return pedidoRepository.findByClienteIdUsuario(idCliente)
    }

    @Transactional(readOnly = true)
    fun obtenerPorEstado(estado: EstadoPedido): List<Pedido> {
        return pedidoRepository.findByEstado(estado)
    }

    @Transactional(readOnly = true)
    fun obtenerPorClienteYEstado(
        idCliente: Int,
        estado: EstadoPedido
    ): List<Pedido> {
        return pedidoRepository.findByClienteIdUsuarioAndEstado(
            idCliente,
            estado
        )
    }

    @Transactional
    fun guardar(pedido: Pedido): Pedido {
        return pedidoRepository.save(pedido)
    }

    @Transactional
    fun crearCompra(request: CompraRequest): Pago {
        val cliente = usuarioRepository.findById(request.idCliente ?: -1).orElse(null)
            ?: throw IllegalArgumentException("Cliente no encontrado")

        var subtotal = BigDecimal.ZERO
        val productos = mutableListOf<Pair<com.glamourstyle.backend.model.Producto, Int>>()

        request.items.forEach { item ->
            val producto = productoRepository.findById(item.idProducto ?: -1).orElse(null)
                ?: throw IllegalArgumentException("Producto no encontrado")
            val cantidad = item.cantidad ?: 0
            if (!producto.estado || producto.stock < cantidad) {
                throw IllegalArgumentException("Stock insuficiente para ${producto.nombre}")
            }
            subtotal = subtotal.add(producto.precio.multiply(BigDecimal(cantidad)))
            productos.add(Pair(producto, cantidad))
        }

        productos.forEach { (producto, cantidad) ->
            producto.stock -= cantidad
            productoRepository.save(producto)
        }

        val pedido = Pedido(
            cliente = cliente,
            subtotal = subtotal,
            impuesto = BigDecimal.ZERO,
            total = subtotal,
            estado = EstadoPedido.PAGADO
        )
        val pedidoGuardado = pedidoRepository.save(pedido)

        val metodo = when (request.metodoPago.trim().uppercase()) {
            "TARJETA" -> MetodoPago.TARJETA
            "TRANSFERENCIA" -> MetodoPago.TRANSFERENCIA
            "EFECTIVO" -> MetodoPago.EFECTIVO
            else -> MetodoPago.OTRO
        }

        val pago = Pago(
            pedido = pedidoGuardado,
            metodoPago = metodo,
            monto = subtotal,
            estado = EstadoPago.APROBADO,
            referencia = "GS-${UUID.randomUUID().toString().substring(0, 8).uppercase()}",
            fechaPago = java.time.LocalDateTime.now()
        )
        return pagoRepository.save(pago)
    }

    @Transactional
    fun eliminar(id: Int) {
        pedidoRepository.deleteById(id)
    }
}