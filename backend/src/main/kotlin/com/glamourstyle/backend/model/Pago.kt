package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "pagos")
class Pago(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    var idPago: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido", nullable = false)
    var pedido: Pedido? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false)
    var metodoPago: MetodoPago = MetodoPago.OTRO,

    @Column(name = "monto", nullable = false, precision = 10, scale = 2)
    var monto: BigDecimal = BigDecimal.ZERO,

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    var estado: EstadoPago = EstadoPago.PENDIENTE,

    @Column(name = "referencia", length = 100)
    var referencia: String? = null,

    @Column(name = "fecha_pago", nullable = false)
    var fechaPago: LocalDateTime? = null
) {
    @PrePersist
    fun prePersist() {
        if (fechaPago == null) {
            fechaPago = LocalDateTime.now()
        }
    }

    @PreUpdate
    fun preUpdate() {
        fechaPago = fechaPago ?: LocalDateTime.now()
    }
}