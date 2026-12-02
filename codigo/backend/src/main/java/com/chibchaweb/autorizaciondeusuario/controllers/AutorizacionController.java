package com.chibchaweb.autorizaciondeusuario.controllers;

import com.chibchaweb.comun.Respuestas;

import com.chibchaweb.autorizaciondeusuario.service.AutorizacionUsuarioService;
import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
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
 * Capa de presentación del Módulo 1. Solo conoce la fachada AutorizacionUsuarioService.
 * RNF-2: tras 3 intentos fallidos de inicio de sesión con un mismo correo, el acceso se bloquea 15 minutos.
 */
@RestController
@RequestMapping("/api/autorizacion")
public class AutorizacionController {

    static final int MAX_INTENTOS = 3;
    static final Duration BLOQUEO = Duration.ofMinutes(15);

    record InicioSesion(String correo, String contraseña) { }

    record Registro(String correo, String contraseña) { }

    private record Intentos(int fallidos, Instant bloqueadoHasta) { }

    private final AutorizacionUsuarioService servicio;
    private final Map<String, Intentos> intentos = new ConcurrentHashMap<>();

    public AutorizacionController(AutorizacionUsuarioService servicio) {
        this.servicio = servicio;
    }

    /** AUTH-03 Iniciar sesión. */
    @PostMapping("/iniciar-sesion")
    public ResponseEntity<Map<String, Object>> iniciarSesion(@RequestBody InicioSesion datos) {
        String clave = datos.correo() == null ? "" : datos.correo().trim().toLowerCase();
        Intentos actuales = intentos.get(clave);
        if (actuales != null && actuales.bloqueadoHasta() != null && Instant.now().isBefore(actuales.bloqueadoHasta())) {
            return ResponseEntity.status(HttpStatus.LOCKED)
                    .body(Respuestas.mensaje("El acceso está bloqueado por 3 intentos fallidos. Intenta de nuevo más tarde."));
        }
        Usuario usuario = servicio.iniciarSesion(datos.correo(), datos.contraseña());
        if (usuario == null) {
            int fallidos = (actuales == null || actuales.bloqueadoHasta() != null ? 0 : actuales.fallidos()) + 1;
            if (fallidos >= MAX_INTENTOS) {
                intentos.put(clave, new Intentos(fallidos, Instant.now().plus(BLOQUEO)));
                return ResponseEntity.status(HttpStatus.LOCKED)
                        .body(Respuestas.mensaje("Credenciales incorrectas. Se alcanzaron 3 intentos y el acceso quedó bloqueado por 15 minutos."));
            }
            intentos.put(clave, new Intentos(fallidos, null));
            Map<String, Object> cuerpo = Respuestas.mensaje("Credenciales incorrectas");
            cuerpo.put("intentosRestantes", MAX_INTENTOS - fallidos);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(cuerpo);
        }
        intentos.remove(clave);
        return ResponseEntity.ok(Respuestas.usuario(usuario));
    }

    /** AUTH-02 Registrar usuario de cliente en el sistema. */
    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody Registro datos) {
        boolean registrado = servicio.registrarUsuarioCliente(datos.correo(), datos.contraseña());
        if (!registrado) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Respuestas.mensaje("Ya existe un usuario registrado con ese correo"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuestas.mensaje("Usuario registrado"));
    }
}
