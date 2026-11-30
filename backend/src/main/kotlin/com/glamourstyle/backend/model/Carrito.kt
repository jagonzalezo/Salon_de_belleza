package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "carritos")
class Carrito(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrito")
    var idCarrito: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    var cliente: Usuario? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    var estado: EstadoCarrito = EstadoCarrito.ACTIVO,

    @Column(name = "fecha_creacion", nullable = false)
    var fechaCreacion: LocalDateTime? = null,

    @Column(name = "fecha_actualizacion", nullable = false)
    var fechaActualizacion: LocalDateTime? = null
) {
    @PrePersist
    fun prePersist() {
        val ahora = LocalDateTime.now()
        if (fechaCreacion == null) {
            fechaCreacion = ahora
        }
        fechaActualizacion = ahora
    }

    @PreUpdate
    fun preUpdate() {
        fechaActualizacion = LocalDateTime.now()
    }
}