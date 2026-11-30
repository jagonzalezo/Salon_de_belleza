package com.glamourstyle.backend.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime

@Entity
@Table(name = "citas")
class Cita(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    var idCita: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    var cliente: Usuario? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estilista")
    var estilista: Usuario? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_servicio", nullable = false)
    var servicio: Servicio? = null,

    @Column(name = "fecha", nullable = false)
    var fecha: LocalDate = LocalDate.now(),

    @Column(name = "hora", nullable = false)
    var hora: LocalTime = LocalTime.MIN,

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    var estado: EstadoCita = EstadoCita.PENDIENTE,

    @Column(name = "observaciones", length = 500)
    var observaciones: String? = null,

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