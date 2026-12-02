
package com.glamourstyle.backend.api

import com.glamourstyle.backend.dto.request.CitaAdminRequest
import com.glamourstyle.backend.dto.request.CitaRequest
import com.glamourstyle.backend.dto.response.CitaResponse
import com.glamourstyle.backend.mapper.CitaMapper
import com.glamourstyle.backend.repository.ServicioRepository
import com.glamourstyle.backend.repository.UsuarioRepository
import com.glamourstyle.backend.service.CitaService
import jakarta.validation.Valid
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/citas")
class CitaController(
    private val citaService: CitaService,
    private val citaMapper: CitaMapper,
    private val usuarioRepository: UsuarioRepository,
    private val servicioRepository: ServicioRepository
) {

    @PostMapping
    fun crearCita(
        @Valid @RequestBody request: CitaRequest
    ): ResponseEntity<Any> {
        val idCliente = request.idCliente ?: return ResponseEntity.badRequest().body(mapOf("mensaje" to "El cliente es obligatorio"))
        val idServicio = request.idServicio ?: return ResponseEntity.badRequest().body(mapOf("mensaje" to "El servicio es obligatorio"))
        val fecha = request.fecha ?: return ResponseEntity.badRequest().body(mapOf("mensaje" to "La fecha es obligatoria"))
        val hora = request.hora ?: return ResponseEntity.badRequest().body(mapOf("mensaje" to "La hora es obligatoria"))

        val cliente = usuarioRepository.findById(idCliente).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("mensaje" to "Cliente no encontrado"))
        val servicio = servicioRepository.findById(idServicio).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mapOf("mensaje" to "Servicio no encontrado"))

        val cita = citaService.crear(
            cliente = cliente,
            servicio = servicio,
            fecha = fecha,
            hora = hora,
            observaciones = request.observaciones
        )

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(citaMapper.toResponse(cita))
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ESTILISTA')")
    fun obtenerTodas(): List<CitaResponse> {
        return citaService.obtenerTodas().map {
            citaMapper.toResponse(it)
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ESTILISTA')")
    fun obtenerPorId(
        @PathVariable id: Int
    ): ResponseEntity<CitaResponse> {

        val cita = citaService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        return ResponseEntity.ok(
            citaMapper.toResponse(cita)
        )
    }

    @GetMapping("/cliente/{idCliente}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    fun obtenerPorCliente(
        @PathVariable idCliente: Int
    ): List<CitaResponse> {
        return citaService.obtenerPorCliente(idCliente).map {
            citaMapper.toResponse(it)
        }
    }

    @GetMapping("/estilista/{idEstilista}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ESTILISTA')")
    fun obtenerPorEstilista(
        @PathVariable idEstilista: Int
    ): List<CitaResponse> {
        return citaService.obtenerPorEstilista(idEstilista).map {
            citaMapper.toResponse(it)
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    fun actualizarCita(
        @PathVariable id: Int,
        @Valid @RequestBody request: CitaAdminRequest
    ): ResponseEntity<Any> {
        val cita = citaService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        if (request.idEstilista != null) {
            val estilista = usuarioRepository.findById(request.idEstilista).orElse(null)
                ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(mapOf("mensaje" to "Estilista no encontrado"))
            cita.estilista = estilista
        }

        if (request.fecha != null) {
            cita.fecha = request.fecha
        }

        if (request.hora != null) {
            cita.hora = request.hora
        }

        if (request.estado != null) {
            cita.estado = request.estado
        }

        if (request.observaciones != null) {
            cita.observaciones = request.observaciones.trim().ifBlank { null }
        }

        return ResponseEntity.ok(
            citaMapper.toResponse(citaService.guardar(cita))
        )
    }

    @PatchMapping("/{id}/finalizar")
    @PreAuthorize("hasRole('ESTILISTA')")
    @Transactional
    fun finalizarCita(
        @PathVariable id: Int,
        authentication: Authentication
    ): ResponseEntity<Any> {
        val cita = citaService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        if (cita.estilista?.usuario != authentication.name) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(mapOf("mensaje" to "Solo puedes finalizar tus citas asignadas"))
        }

        cita.estado = com.glamourstyle.backend.model.EstadoCita.ATENDIDA
        return ResponseEntity.ok(citaMapper.toResponse(citaService.guardar(cita)))
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun cancelarCita(@PathVariable id: Int): ResponseEntity<Void> {
        val cita = citaService.obtenerPorId(id)
            ?: return ResponseEntity.notFound().build()

        cita.estado = com.glamourstyle.backend.model.EstadoCita.CANCELADA
        citaService.guardar(cita)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/{id}/eliminar")
    @PreAuthorize("hasRole('ADMIN')")
    fun eliminarCita(@PathVariable id: Int): ResponseEntity<Any> {
        if (citaService.obtenerPorId(id) == null) {
            return ResponseEntity.notFound().build()
        }

        return try {
            citaService.eliminar(id)
            ResponseEntity.noContent().build()
        } catch (_: DataIntegrityViolationException) {
            ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("mensaje" to "No se puede eliminar la cita porque tiene otros registros asociados."))
        }
    }
}
