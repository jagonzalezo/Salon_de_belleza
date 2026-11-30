package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "productos")
class Producto(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    var idProducto: Int? = null,

    @Column(name = "nombre", nullable = false, length = 150)
    var nombre: String = "",

    @Column(name = "descripcion", length = 500)
    var descripcion: String? = null,

    @Column(name = "categoria", nullable = false, length = 100)
    var categoria: String = "",

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    var precio: BigDecimal = BigDecimal.ZERO,

    @Column(name = "stock", nullable = false)
    var stock: Int = 0,

    @Column(name = "imagen", length = 255)
    var imagen: String? = null,

    @Column(name = "estado", nullable = false)
    var estado: Boolean = true,

    @Column(name = "fecha_registro", nullable = false)
    var fechaRegistro: LocalDateTime? = null,

    @Column(name = "fecha_actualizacion", nullable = false)
    var fechaActualizacion: LocalDateTime? = null
) {
    @PrePersist
    fun prePersist() {
        val ahora = LocalDateTime.now()
        if (fechaRegistro == null) {
            fechaRegistro = ahora
        }
        fechaActualizacion = ahora
    }

    @PreUpdate
    fun preUpdate() {
        fechaActualizacion = LocalDateTime.now()
    }
}