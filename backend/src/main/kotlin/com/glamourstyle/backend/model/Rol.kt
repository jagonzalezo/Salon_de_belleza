package com.glamourstyle.backend.model

import jakarta.persistence.*

@Entity
@Table(name = "roles")
class Rol(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    var idRol: Int? = null,

    @Column(name = "nombre", nullable = false, length = 30, unique = true)
    var nombre: String = "",

    @Column(name = "descripcion", length = 150)
    var descripcion: String? = null,

    @Column(name = "estado", nullable = false)
    var estado: Boolean = true
)
