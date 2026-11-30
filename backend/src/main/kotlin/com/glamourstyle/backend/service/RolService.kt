package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.Rol
import com.glamourstyle.backend.repository.RolRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.Optional

@Service
class RolService(
    private val rolRepository: RolRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<Rol> {
        return rolRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Optional<Rol> {
        return rolRepository.findById(id)
    }

    @Transactional
    fun guardar(rol: Rol): Rol {
        return rolRepository.save(rol)
    }

    @Transactional
    fun eliminar(id: Int) {
        rolRepository.deleteById(id)
    }

    @Transactional(readOnly = true)
    fun existe(id: Int): Boolean {
        return rolRepository.existsById(id)
    }
}