package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.CategoriaServicio
import com.glamourstyle.backend.repository.CategoriaServicioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CategoriaServicioService(
    private val categoriaRepository: CategoriaServicioRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodas(): List<CategoriaServicio> {
        return categoriaRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): CategoriaServicio? {
        return categoriaRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun buscarPorNombre(nombre: String): CategoriaServicio? {
        return categoriaRepository.findByNombre(nombre)
    }

    @Transactional(readOnly = true)
    fun existeNombre(nombre: String): Boolean {
        return categoriaRepository.existsByNombre(nombre)
    }

    @Transactional
    fun guardar(categoria: CategoriaServicio): CategoriaServicio {
        return categoriaRepository.save(categoria)
    }

    @Transactional
    fun eliminar(id: Int) {
        categoriaRepository.deleteById(id)
    }
}