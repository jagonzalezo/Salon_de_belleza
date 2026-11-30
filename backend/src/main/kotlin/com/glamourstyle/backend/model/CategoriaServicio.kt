package com.glamourstyle.backend.model

import jakarta.persistence.*

@Entity
@Table(name = "categorias_servicio")
class CategoriaServicio(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    var idCategoria: Int? = null,

    @Column(name = "nombre", nullable = false, length = 50)
    var nombre: String = "",

    @Column(name = "descripcion", length = 200)
    var descripcion: String? = null,

    @Column(name = "estado", nullable = false)
    var estado: Boolean = true
)
