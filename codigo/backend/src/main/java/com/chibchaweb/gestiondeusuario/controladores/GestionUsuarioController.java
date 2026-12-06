package com.chibchaweb.gestiondeusuario.controladores;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import com.chibchaweb.gestiondeusuario.servicios.GestionUsuarioService;
import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la creación de cuentas de usuario para el personal. Las respuestas llevan el cuerpo
 * {@code {"mensaje": "..."}}.
 */
@RestController
@RequestMapping("/api/gestion-usuarios")
public class GestionUsuarioController {

    private final GestionUsuarioService servicio;

    /** @param servicio fachada del módulo de gestión de usuarios */
    public GestionUsuarioController(GestionUsuarioService servicio) {
        this.servicio = servicio;
    }

    /**
     * Crea una cuenta.
     *
     * @param credencialesCreacion correo, contraseña y nombre del rol de la cuenta (cuerpo JSON)
     * @return 201 si se creó; 400 si un dato no es válido; 409 si el correo ya existe; 503 si falla la base de datos
     */
    @PostMapping("/usuarios")
    public ResponseEntity<Map<String, String>> crearUsuario(@RequestBody CredencialesRegistroDTO credencialesCreacion) {
        try {
            servicio.crearUsuario(credencialesCreacion);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensaje", "Usuario creado"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }
}
