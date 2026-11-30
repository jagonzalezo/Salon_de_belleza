package com.glamourstyle.backend.config

import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component

@Component
class FotoPerfilSchemaMigrator(
    private val jdbcTemplate: JdbcTemplate
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        val tipoActual = obtenerTipoColumna()
        if (!tipoActual.equals("longtext", ignoreCase = true)) {
            logger.info("Ampliando usuarios.foto_perfil de {} a LONGTEXT", tipoActual)
            jdbcTemplate.execute("ALTER TABLE usuarios MODIFY COLUMN foto_perfil LONGTEXT NULL")
        }

        val tipoFinal = obtenerTipoColumna()
        check(tipoFinal.equals("longtext", ignoreCase = true)) {
            "No se pudo migrar usuarios.foto_perfil a LONGTEXT."
        }
    }

    private fun obtenerTipoColumna(): String {
        return jdbcTemplate.queryForObject(
            """
                SELECT DATA_TYPE
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = 'usuarios'
                  AND COLUMN_NAME = 'foto_perfil'
            """.trimIndent(),
            String::class.java
        ) ?: throw IllegalStateException("No se encontró usuarios.foto_perfil en la base de datos actual.")
    }

    companion object {
        private val logger = LoggerFactory.getLogger(FotoPerfilSchemaMigrator::class.java)
    }
}
