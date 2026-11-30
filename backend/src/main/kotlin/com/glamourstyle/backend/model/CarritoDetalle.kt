package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(
    name = "carrito_detalle",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_carrito_producto",
            columnNames = ["id_carrito", "id_producto"]
        )
    ]
)
class CarritoDetalle(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    var idDetalle: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_carrito", nullable = false)
    var carrito: Carrito? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    var producto: Producto? = null,

    @Column(name = "cantidad", nullable = false)
    var cantidad: Int = 1,

    @Column(
        name = "precio_unitario",
        nullable = false,
        precision = 10,
        scale = 2
    )
    var precioUnitario: BigDecimal = BigDecimal.ZERO
)