package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "servicios")
class Servicio(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio")
    var idServicio: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    var categoria: CategoriaServicio? = null,

    @Column(name = "nombre", nullable = false, length = 100)
    var nombre: String = "",

    @Column(name = "descripcion", length = 255)
    var descripcion: String? = null,

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    var precio: BigDecimal = BigDecimal.ZERO,

    @Column(name = "duracion_minutos", nullable = false)
    var duracionMinutos: Int = 0,

    @Column(name = "estado", nullable = false)
    var estado: Boolean = true
)
