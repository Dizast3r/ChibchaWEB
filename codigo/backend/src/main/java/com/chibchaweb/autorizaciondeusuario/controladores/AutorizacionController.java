package com.chibchaweb.autorizaciondeusuario.controladores;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.UsuarioDTO;
import com.chibchaweb.autorizaciondeusuario.servicios.AutorizacionUsuarioService;
import com.chibchaweb.comun.Mensaje;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP el inicio de sesión y el registro de clientes.
 *
 * <p>Además lleva la cuenta de intentos fallidos por correo: al tercer intento fallido seguido, el
 * acceso con ese correo se bloquea durante 15 minutos. El conteo se guarda en memoria, así que se
 * reinicia si el servidor se reinicia.</p>
 */
@RestController
@RequestMapping("/api/autorizacion")
public class AutorizacionController {

    /** Intentos fallidos permitidos antes de bloquear el acceso. */
    static final int MAX_INTENTOS = 3;
    /** Tiempo que dura el bloqueo. */
    static final Duration BLOQUEO = Duration.ofMinutes(15);

    /** Intentos fallidos acumulados para un correo y, si está bloqueado, hasta cuándo. */
    private record Intentos(int fallidos, Instant bloqueadoHasta) { }

    private final AutorizacionUsuarioService servicio;
    private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();

    /** @param servicio fachada del módulo de autorización */
    public AutorizacionController(AutorizacionUsuarioService servicio) {
        this.servicio = servicio;
    }

    /**
     * Inicia sesión.
     *
     * @param credenciales correo y contraseña
     * @return 200 con el usuario; 401 si las credenciales no coinciden (con los intentos restantes);
     *         423 si el correo está bloqueado
     */
    @PostMapping("/iniciar-sesion")
    public ResponseEntity<?> iniciarSesion(@RequestBody CredencialesDTO credenciales) {
        String clave = credenciales.getCorreo() == null ? "" : credenciales.getCorreo().trim().toLowerCase();
        Intentos actuales = intentos.get(clave);
        if (actuales != null && actuales.bloqueadoHasta() != null && Instant.now().isBefore(actuales.bloqueadoHasta())) {
            return ResponseEntity.status(HttpStatus.LOCKED)
                    .body(new Mensaje("El acceso está bloqueado por 3 intentos fallidos. Intenta de nuevo más tarde."));
        }
        UsuarioDTO usuario = servicio.iniciarSesion(credenciales);
        if (usuario == null) {
            // Si el bloqueo anterior ya venció, el conteo vuelve a empezar desde cero.
            int fallidos = (actuales == null || actuales.bloqueadoHasta() != null ? 0 : actuales.fallidos()) + 1;
            if (fallidos >= MAX_INTENTOS) {
                intentos.put(clave, new Intentos(fallidos, Instant.now().plus(BLOQUEO)));
                return ResponseEntity.status(HttpStatus.LOCKED)
                        .body(new Mensaje("Credenciales incorrectas. Se alcanzaron 3 intentos y el acceso quedó bloqueado por 15 minutos."));
            }
            intentos.put(clave, new Intentos(fallidos, null));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Credenciales incorrectas", "intentosRestantes", MAX_INTENTOS - fallidos));
        }
        intentos.remove(clave);
        return ResponseEntity.ok(usuario);
    }

    /**
     * Registra una cuenta de cliente.
     *
     * @param credenciales correo y contraseña elegidos
     * @return 201 si se creó; 409 si ya existe una cuenta con ese correo
     */
    @PostMapping("/registro")
    public ResponseEntity<Mensaje> registrar(@RequestBody CredencialesDTO credenciales) {
        if (!servicio.registrarUsuarioCliente(credenciales)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new Mensaje("Ya existe un usuario registrado con ese correo"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new Mensaje("Usuario registrado"));
    }
}
