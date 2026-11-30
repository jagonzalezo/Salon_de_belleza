
package com.glamourstyle.backend.service

import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
class JwtService(
    private val jwtEncoder: JwtEncoder
) {

    fun generarToken(authentication: Authentication): String {

        val ahora = Instant.now()

        val roles = authentication.authorities.map {
            it.authority
        }

        val claims = JwtClaimsSet.builder()
            .issuer("glamour-style-backend")
            .issuedAt(ahora)
            .expiresAt(ahora.plus(60, ChronoUnit.MINUTES))
            .subject(authentication.name)
            .claim("roles", roles)
            .build()

        val header = JwsHeader.with(MacAlgorithm.HS256).build()

        return jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).tokenValue
    }
}
