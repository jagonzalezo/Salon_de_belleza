package com.glamourstyle.backend.config

import com.glamourstyle.backend.model.CategoriaServicio
import com.glamourstyle.backend.model.Producto
import com.glamourstyle.backend.model.Rol
import com.glamourstyle.backend.model.Servicio
import com.glamourstyle.backend.model.Usuario
import com.glamourstyle.backend.repository.CategoriaServicioRepository
import com.glamourstyle.backend.repository.ProductoRepository
import com.glamourstyle.backend.repository.RolRepository
import com.glamourstyle.backend.repository.ServicioRepository
import com.glamourstyle.backend.repository.UsuarioRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.password.PasswordEncoder
import java.math.BigDecimal

@Configuration
class DataInitializer {

    @Bean
    fun cargarDatosIniciales(
        rolRepository: RolRepository,
        usuarioRepository: UsuarioRepository,
        categoriaServicioRepository: CategoriaServicioRepository,
        servicioRepository: ServicioRepository,
        productoRepository: ProductoRepository,
        passwordEncoder: PasswordEncoder,
        @Value("\${app.bootstrap.demo-admin:false}") bootstrapDemoAdmin: Boolean,
        @Value("\${app.demo-user-password:}") demoUserPassword: String
    ): ApplicationRunner = ApplicationRunner {
        val rolesEsperados = listOf(
            "ADMIN" to "Administrador del sistema",
            "ESTILISTA" to "Profesional de belleza",
            "CLIENTE" to "Cliente del salón"
        )

        rolesEsperados.forEach { (nombre, descripcion) ->
            val rolExistente = rolRepository.findByNombre(nombre)
            if (rolExistente == null) {
                rolRepository.save(
                    Rol(
                        nombre = nombre,
                        descripcion = descripcion,
                        estado = true
                    )
                )
            }
        }

        if (categoriaServicioRepository.count() == 0L) {
            val cabello = categoriaServicioRepository.save(CategoriaServicio(nombre = "Cabello", descripcion = "Servicios de corte, color y tratamiento", estado = true))
            val manos = categoriaServicioRepository.save(CategoriaServicio(nombre = "Manos", descripcion = "Manicure y cuidado de manos", estado = true))
            val pies = categoriaServicioRepository.save(CategoriaServicio(nombre = "Pies", descripcion = "Pedicure y cuidado de pies", estado = true))

            val servicios = listOf(
                Servicio(categoria = cabello, nombre = "Corte de cabello", descripcion = "Corte moderno y estilo personal", precio = BigDecimal("35.00"), duracionMinutos = 45, estado = true),
                Servicio(categoria = cabello, nombre = "Coloración", descripcion = "Tinte y brillo con tono personalizado", precio = BigDecimal("70.00"), duracionMinutos = 90, estado = true),
                Servicio(categoria = cabello, nombre = "Tratamiento capilar", descripcion = "Hidratación profunda y reconstrucción", precio = BigDecimal("50.00"), duracionMinutos = 60, estado = true),
                Servicio(categoria = manos, nombre = "Manicure clásico", descripcion = "Limpieza, corte y esmaltado", precio = BigDecimal("25.00"), duracionMinutos = 45, estado = true),
                Servicio(categoria = manos, nombre = "Manicure spa", descripcion = "Tratamiento relajante con hidratación", precio = BigDecimal("40.00"), duracionMinutos = 60, estado = true),
                Servicio(categoria = pies, nombre = "Pedicure clásico", descripcion = "Cuidado y esmaltado de pies", precio = BigDecimal("30.00"), duracionMinutos = 50, estado = true),
                Servicio(categoria = pies, nombre = "Pedicure spa", descripcion = "Relajación con exfoliación y crema", precio = BigDecimal("45.00"), duracionMinutos = 70, estado = true)
            )

            servicioRepository.saveAll(servicios)
        }

        if (productoRepository.count() == 0L) {
            val productos = listOf(
                Producto(
                    nombre = "Sérum reparador",
                    descripcion = "Tratamiento intensivo para cabello dañado y seco.",
                    categoria = "Cosméticos",
                    precio = BigDecimal("42.00"),
                    stock = 18,
                    imagen = "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&w=900&q=80",
                    estado = true
                ),
                Producto(
                    nombre = "Crema hidratante facial",
                    descripcion = "Hidratación profunda con ácido hialurónico y aloe vera.",
                    categoria = "Cremas",
                    precio = BigDecimal("36.50"),
                    stock = 22,
                    imagen = "https://images.unsplash.com/photo-1556228578-8c89e6adf883?auto=format&fit=crop&w=900&q=80",
                    estado = true
                ),
                Producto(
                    nombre = "Kit tratamiento capilar",
                    descripcion = "Set de cuidado con shampoo, acondicionador y mascarilla.",
                    categoria = "Tratamientos",
                    precio = BigDecimal("58.00"),
                    stock = 14,
                    imagen = "https://images.unsplash.com/photo-1521590832167-7ae0f6f1d9d7?auto=format&fit=crop&w=900&q=80",
                    estado = true
                ),
                Producto(
                    nombre = "Fijador de estilo",
                    descripcion = "Fijación flexible para looks con volumen y movimiento.",
                    categoria = "Fijadores",
                    precio = BigDecimal("28.90"),
                    stock = 26,
                    imagen = "https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=900&q=80",
                    estado = true
                )
            )

            productoRepository.saveAll(productos)
        }

        if (usuarioRepository.count() == 0L) {
            val adminRol = rolRepository.findByNombre("ADMIN")
                ?: throw IllegalStateException("El rol ADMIN debe existir antes de crear usuarios demo.")
            val estilistaRol = rolRepository.findByNombre("ESTILISTA")
                ?: throw IllegalStateException("El rol ESTILISTA debe existir antes de crear usuarios demo.")
            val clienteRol = rolRepository.findByNombre("CLIENTE")
                ?: throw IllegalStateException("El rol CLIENTE debe existir antes de crear usuarios demo.")

            val passwordDemo = demoUserPassword.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Define DEMO_USER_PASSWORD en .env para crear usuarios de demostración.")
            val passwordHashDemo = passwordEncoder.encode(passwordDemo).orEmpty()

            val adminUsuario = Usuario(
                rol = adminRol,
                nombres = "Administrador",
                apellidos = "Principal",
                email = "admin@glamourstyle.local",
                telefono = "5550001",
                usuario = "admin",
                passwordHash = passwordHashDemo,
                estado = true
            )
            val estilistaUsuario = Usuario(
                rol = estilistaRol,
                nombres = "Estilista",
                apellidos = "Demo",
                email = "estilista@glamourstyle.local",
                telefono = "5550002",
                usuario = "estilista",
                passwordHash = passwordHashDemo,
                estado = true
            )
            val clienteUsuario = Usuario(
                rol = clienteRol,
                nombres = "Cliente",
                apellidos = "Demo",
                email = "cliente@glamourstyle.local",
                telefono = "5550003",
                usuario = "cliente",
                passwordHash = passwordHashDemo,
                estado = true
            )

            if (usuarioRepository.findByUsuario(adminUsuario.usuario.orEmpty()) == null) {
                usuarioRepository.save(adminUsuario)
            }
            if (usuarioRepository.findByUsuario(estilistaUsuario.usuario.orEmpty()) == null) {
                usuarioRepository.save(estilistaUsuario)
            }
            if (usuarioRepository.findByUsuario(clienteUsuario.usuario.orEmpty()) == null) {
                usuarioRepository.save(clienteUsuario)
            }
        }

        if (bootstrapDemoAdmin && usuarioRepository.findByUsuario("admin") == null) {
            val passwordDemo = demoUserPassword.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Define DEMO_USER_PASSWORD en .env para restaurar el administrador.")
            val adminRol = rolRepository.findByNombre("ADMIN")
                ?: throw IllegalStateException("El rol ADMIN debe existir antes de restaurar la cuenta demo.")
            val emailAdmin = "admin@glamourstyle.local"
            if (usuarioRepository.existsByEmail(emailAdmin)) {
                throw IllegalStateException("No se pudo restaurar admin: el correo demo ya está en uso.")
            }

            usuarioRepository.save(
                Usuario(
                    rol = adminRol,
                    nombres = "Administrador",
                    apellidos = "Principal",
                    email = emailAdmin,
                    telefono = "5550001",
                    usuario = "admin",
                    passwordHash = passwordEncoder.encode(passwordDemo).orEmpty(),
                    estado = true
                )
            )
        }
    }
}
