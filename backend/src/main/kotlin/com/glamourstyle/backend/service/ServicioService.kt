package com.glamourstyle.backend.service

import com.glamourstyle.backend.dto.response.ServicioResponse
import com.glamourstyle.backend.mapper.ServicioMapper
import com.glamourstyle.backend.model.Servicio
import com.glamourstyle.backend.repository.ServicioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ServicioService(
    private val servicioRepository: ServicioRepository,
    private val servicioMapper: ServicioMapper
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<ServicioResponse> {
        return servicioRepository.findAll().map {
            servicioMapper.toResponse(it)
        }
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): ServicioResponse? {
        val servicio = servicioRepository.findById(id).orElse(null)
            ?: return null

        return servicioMapper.toResponse(servicio)
    }

    @Transactional(readOnly = true)
    fun buscarPorNombre(nombre: String): Servicio? {
        return servicioRepository.findByNombre(nombre)
    }

    @Transactional(readOnly = true)
    fun obtenerPorCategoria(idCategoria: Int): List<ServicioResponse> {
        return servicioRepository.findByCategoriaIdCategoria(idCategoria).map {
            servicioMapper.toResponse(it)
        }
    }

    @Transactional(readOnly = true)
    fun obtenerPorEstado(estado: Boolean): List<Servicio> {
        return servicioRepository.findByEstado(estado)
    }

    @Transactional
    fun guardar(servicio: Servicio): Servicio {
        return servicioRepository.save(servicio)
    }

    @Transactional
    fun eliminar(id: Int) {
        servicioRepository.deleteById(id)
    }
}
