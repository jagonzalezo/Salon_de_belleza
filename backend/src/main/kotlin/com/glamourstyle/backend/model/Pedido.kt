package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "pedidos")
class Pedido(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    var idPedido: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    var cliente: Usuario? = null,

    @Column(name = "fecha_pedido", nullable = false)
    var fechaPedido: LocalDateTime? = null,

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    var subtotal: BigDecimal = BigDecimal.ZERO,

    @Column(name = "impuesto", nullable = false, precision = 10, scale = 2)
    var impuesto: BigDecimal = BigDecimal.ZERO,

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    var total: BigDecimal = BigDecimal.ZERO,

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    var estado: EstadoPedido = EstadoPedido.PENDIENTE
) {
    @PrePersist
    fun prePersist() {
        if (fechaPedido == null) {
            fechaPedido = LocalDateTime.now()
        }
    }

    @PreUpdate
    fun preUpdate() {
        fechaPedido = fechaPedido ?: LocalDateTime.now()
    }
}