
package com.glamourstyle.backend.config

import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.nimbusds.jose.proc.SecurityContext
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import java.util.Base64

@Configuration
class JwtConfig(
    @Value("\${app.jwt.secret}")
    private val jwtSecret: String
) {

    private fun obtenerClave(): SecretKey {
        val claveBytes = Base64.getDecoder().decode(jwtSecret)

        require(claveBytes.size >= 32) {
            "La clave JWT debe tener al menos 256 bits"
        }

        return SecretKeySpec(claveBytes, "HmacSHA256")
    }

    @Bean
    fun jwtEncoder(): JwtEncoder {
        return NimbusJwtEncoder(
            ImmutableSecret<SecurityContext>(obtenerClave())
        )
    }

    @Bean
    fun jwtDecoder(): JwtDecoder {
        return NimbusJwtDecoder
            .withSecretKey(obtenerClave())
            .macAlgorithm(MacAlgorithm.HS256)
            .build()
    }
}
