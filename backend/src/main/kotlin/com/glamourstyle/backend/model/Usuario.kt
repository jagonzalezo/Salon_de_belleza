package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "usuarios")
class Usuario(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    var idUsuario: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    var rol: Rol? = null,

    @Column(name = "nombres", nullable = false, length = 100)
    var nombres: String = "",

    @Column(name = "apellidos", nullable = false, length = 100)
    var apellidos: String = "",

    @Column(name = "email", nullable = false, length = 150, unique = true)
    var email: String = "",

    @Column(name = "telefono", length = 20)
    var telefono: String? = null,

    @Column(name = "usuario", nullable = false, length = 50, unique = true)
    var usuario: String = "",

    @Column(name = "password_hash", nullable = false, length = 255)
    var passwordHash: String = "",

    @Column(name = "estado", nullable = false)
    var estado: Boolean = true,

    @Column(name = "foto_perfil", columnDefinition = "LONGTEXT")
    var fotoPerfil: String? = null,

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
