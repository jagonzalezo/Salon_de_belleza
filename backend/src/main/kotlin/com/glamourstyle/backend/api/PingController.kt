
package com.glamourstyle.backend.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class PingController {

    @GetMapping("/ping")
    fun ping(): Map<String, String> {
        return mapOf(
            "status" to "OK",
            "message" to "Glamour & Style API funcionando correctamente"
        )
    }
}
