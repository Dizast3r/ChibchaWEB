package com.chibchaweb.autorizaciondeusuario.controladores;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesInicioDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.UsuarioDTO;
import com.chibchaweb.autorizaciondeusuario.servicios.AutorizacionUsuarioService;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP las dos operaciones de {@link AutorizacionUsuarioService}: iniciar sesión y registrar
 * un cliente. El cuerpo de las peticiones es un {@link CredencialesInicioDTO} o un {@link CredencialesRegistroDTO}.
 *
 * <p>Además lleva la cuenta de intentos fallidos por correo: al tercer intento fallido seguido, el
 * acceso con ese correo se bloquea durante 15 minutos. El conteo se guarda en memoria, así que se
 * reinicia si el servidor se reinicia. Las respuestas de error llevan el cuerpo {@code {"mensaje": "..."}}.</p>
 */
@RestController
@RequestMapping("/api/autorizacion")
public class AutorizacionController {

    private final AutorizacionUsuarioService servicio;
    /** Intentos fallidos seguidos por correo. */
    private final Map<String, Integer> intentosFallidos = new ConcurrentHashMap<>();
    /** Correos bloqueados y el momento en que vence su bloqueo. */
    private final Map<String, Instant> bloqueos = new ConcurrentHashMap<>();

    /** @param servicio fachada del módulo de autorización */
    public AutorizacionController(AutorizacionUsuarioService servicio) {
        this.servicio = servicio;
    }

    /**
     * Inicia sesión.
     *
     * @param credenciales correo y contraseña
     * @return 200 con el {@link UsuarioDTO}; 400 si faltan datos; 401 con los intentos restantes si las
     *         credenciales no coinciden; 423 si el correo está bloqueado; 503 si falla la base de datos
     */
    @PostMapping("/iniciar-sesion")
    public ResponseEntity<?> iniciarSesion(@RequestBody CredencialesInicioDTO credenciales) {
        String correo = credenciales.getCorreo() == null ? "" : credenciales.getCorreo().trim().toLowerCase();
        Instant bloqueadoHasta = bloqueos.get(correo);
        if (bloqueadoHasta != null && Instant.now().isBefore(bloqueadoHasta)) {
            return ResponseEntity.status(HttpStatus.LOCKED)
                    .body(Map.of("mensaje", "El acceso está bloqueado por 3 intentos fallidos. Intenta de nuevo más tarde."));
        }
        if (bloqueadoHasta != null) {
            // El bloqueo ya venció: el conteo vuelve a empezar desde cero.
            bloqueos.remove(correo);
            intentosFallidos.remove(correo);
        }
        UsuarioDTO usuario;
        try {
            usuario = servicio.iniciarSesion(credenciales);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
        if (usuario == null) {
            int fallidos = intentosFallidos.merge(correo, 1, Integer::sum);
            if (fallidos >= 3) {
                bloqueos.put(correo, Instant.now().plusSeconds(15 * 60));
                return ResponseEntity.status(HttpStatus.LOCKED)
                        .body(Map.of("mensaje", "Credenciales incorrectas. Se alcanzaron 3 intentos y el acceso quedó bloqueado por 15 minutos."));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Credenciales incorrectas", "intentosRestantes", 3 - fallidos));
        }
        intentosFallidos.remove(correo);
        return ResponseEntity.ok(usuario);
    }

    /**
     * Registra una cuenta de cliente.
     *
     * @param credenciales correo y contraseña elegidos
     * @return 201 si se creó; 400 si los datos no son válidos; 409 si ya existe una cuenta con ese correo;
     *         503 si falla la base de datos
     */
    @PostMapping("/registro")
    public ResponseEntity<Map<String, String>> registrar(@RequestBody CredencialesRegistroDTO credenciales) {
        try {
            if (!servicio.registrarUsuarioCliente(credenciales)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", "Ya existe un usuario registrado con ese correo"));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensaje", "Usuario registrado"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        } catch (DataAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("mensaje", "Ocurrió un error en la base de datos, intenta más tarde."));
        }
    }
}
