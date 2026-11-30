package com.glamourstyle.backend.mapper

import com.glamourstyle.backend.dto.response.CitaResponse
import com.glamourstyle.backend.model.Cita
import org.springframework.stereotype.Component

@Component
class CitaMapper {

    fun toResponse(cita: Cita): CitaResponse {

        val servicio = requireNotNull(cita.servicio) {
            "La cita no tiene un servicio asociado"
        }

        val idCita = requireNotNull(cita.idCita) {
            "La cita no tiene identificador"
        }

        val idCliente = requireNotNull(cita.cliente?.idUsuario) {
            "La cita no tiene un cliente válido"
        }

        val idServicio = requireNotNull(servicio.idServicio) {
            "El servicio no tiene identificador"
        }

        return CitaResponse(
            idCita = idCita,
            idCliente = idCliente,
            nombreCliente = "${cita.cliente!!.nombres} ${cita.cliente!!.apellidos}",
            idEstilista = cita.estilista?.idUsuario,
            nombreEstilista = cita.estilista?.let {
                "${it.nombres} ${it.apellidos}"
            },
            idServicio = idServicio,
            nombreServicio = servicio.nombre,
            fecha = cita.fecha,
            hora = cita.hora,
            estado = cita.estado,
            observaciones = cita.observaciones,
            fotoCliente = cita.cliente?.fotoPerfil,
            fotoEstilista = cita.estilista?.fotoPerfil
        )
    }
}