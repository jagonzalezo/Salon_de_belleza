package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.response.RolOptionResponse
import com.glamourstyle.backend.service.RolService
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/roles")
class RolController(
    private val rolService: RolService
) {

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun obtenerRoles(): List<RolOptionResponse> {
        val rolesDisponibles = rolService.obtenerTodos()
            .filter { it.estado }
            .mapNotNull { rol ->
                val nombre = when (rol.nombre.trim().uppercase()) {
                    "ADMIN", "ADMINISTRADOR" -> "ADMIN"
                    "ESTILISTA", "EMPLEADO" -> "ESTILISTA"
                    "CLIENTE" -> "CLIENTE"
                    else -> null
                }
                nombre?.let { it to rol }
            }
            .groupBy({ it.first }, { it.second })

        return listOf("ADMIN", "ESTILISTA", "CLIENTE").mapNotNull { nombre ->
            val rol = rolesDisponibles[nombre]
                ?.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }
                ?: rolesDisponibles[nombre]?.firstOrNull()
                ?: return@mapNotNull null

            RolOptionResponse(
                idRol = requireNotNull(rol.idRol) { "El rol no tiene identificador" },
                nombre = nombre
            )
        }
    }
}
