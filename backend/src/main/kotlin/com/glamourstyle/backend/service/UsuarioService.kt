package com.glamourstyle.backend.service

import com.glamourstyle.backend.model.Usuario
import com.glamourstyle.backend.repository.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository
) {

    @Transactional(readOnly = true)
    fun obtenerTodos(): List<Usuario> {
        return usuarioRepository.findAll()
    }

    @Transactional(readOnly = true)
    fun obtenerPorId(id: Int): Usuario? {
        return usuarioRepository.findById(id).orElse(null)
    }

    @Transactional(readOnly = true)
    fun buscarPorEmail(email: String): Usuario? {
        return usuarioRepository.findByEmail(email)
    }

    @Transactional(readOnly = true)
    fun buscarPorUsuario(usuario: String): Usuario? {
        return usuarioRepository.findByUsuario(usuario)
    }

    @Transactional(readOnly = true)
    fun existeEmail(email: String): Boolean {
        return usuarioRepository.existsByEmail(email)
    }

    @Transactional(readOnly = true)
    fun existeUsuario(usuario: String): Boolean {
        return usuarioRepository.existsByUsuario(usuario)
    }

    @Transactional(readOnly = true)
    fun contarAdministradoresActivos(): Long {
        return usuarioRepository.contarAdministradoresActivos()
    }

    @Transactional
    fun guardar(usuario: Usuario): Usuario {
        return usuarioRepository.save(usuario)
    }

    @Transactional
    fun eliminar(id: Int) {
        usuarioRepository.deleteById(id)
    }
}