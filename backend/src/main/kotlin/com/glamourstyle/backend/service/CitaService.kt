package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.Cita
import com.glamourstyle.backend.model.EstadoCita
import com.glamourstyle.backend.model.Servicio
import com.glamourstyle.backend.model.Usuario
import com.glamourstyle.backend.repository.CitaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class CitaService(
    private val citaRepository: CitaRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodas(): List<Cita> {
        return citaRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Cita? {
        return citaRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun obtenerPorCliente(idCliente: Int): List<Cita> {
        return citaRepository.findByClienteIdUsuario(idCliente)
    }

    @Transactional(readOnly = true)
    fun obtenerPorEstilista(idEstilista: Int): List<Cita> {
        return citaRepository.findByEstilistaIdUsuario(idEstilista)
    }

    @Transactional(readOnly = true)
    fun obtenerPorFecha(fecha: LocalDate): List<Cita> {
        return citaRepository.findByFecha(fecha)
    }

    @Transactional(readOnly = true)
    fun obtenerPorEstado(estado: EstadoCita): List<Cita> {
        return citaRepository.findByEstado(estado)
    }

    @Transactional
    fun guardar(cita: Cita): Cita {
        return citaRepository.save(cita)
    }

    @Transactional
    fun crear(
        cliente: Usuario,
        servicio: Servicio,
        fecha: LocalDate,
        hora: java.time.LocalTime,
        observaciones: String?
    ): Cita {
        val cita = Cita(
            cliente = cliente,
            servicio = servicio,
            fecha = fecha,
            hora = hora,
            estado = EstadoCita.PENDIENTE,
            observaciones = observaciones
        )
        return citaRepository.save(cita)
    }

    @Transactional
    fun eliminar(id: Int) {
        citaRepository.deleteById(id)
    }
}