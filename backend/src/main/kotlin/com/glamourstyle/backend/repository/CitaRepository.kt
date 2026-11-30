package com.glamourstyle.backend.repository

import com.glamourstyle.backend.model.Cita
import com.glamourstyle.backend.model.EstadoCita
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate
import java.util.Optional

interface CitaRepository : JpaRepository<Cita, Int> {

    @EntityGraph(attributePaths = ["cliente", "estilista", "servicio"])
    override fun findAll(): List<Cita>

    @EntityGraph(attributePaths = ["cliente", "estilista", "servicio"])
    override fun findById(id: Int): Optional<Cita>

    @EntityGraph(attributePaths = ["cliente", "estilista", "servicio"])
    fun findByClienteIdUsuario(idCliente: Int): List<Cita>

    @EntityGraph(attributePaths = ["cliente", "estilista", "servicio"])
    fun findByEstilistaIdUsuario(idEstilista: Int): List<Cita>

    fun findByFecha(fecha: LocalDate): List<Cita>

    fun findByEstado(estado: EstadoCita): List<Cita>

    fun findByClienteIdUsuarioAndFecha(idCliente: Int, fecha: LocalDate): List<Cita>
}