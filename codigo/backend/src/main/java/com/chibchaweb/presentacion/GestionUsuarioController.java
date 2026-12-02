package com.chibchaweb.presentacion;

import com.chibchaweb.autorizaciondeusuario.Rol;
import com.chibchaweb.autorizaciondeusuario.Usuario;
import com.chibchaweb.gestiondeusuario.GestionUsuarioService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Capa de presentación del Módulo 5 – Gestión de Usuarios. Solo conoce la fachada GestionUsuarioService. */
@RestController
@RequestMapping("/api/gestion-usuarios")
public class GestionUsuarioController {

    record NuevoUsuario(String nombres, String apellidos, String contraseña, String correo, String rol) { }

    private final GestionUsuarioService servicio;

    public GestionUsuarioController(GestionUsuarioService servicio) {
        this.servicio = servicio;
    }

    /** UGST-02 Crear usuarios. */
    @PostMapping("/usuarios")
    public ResponseEntity<Map<String, Object>> crearUsuario(@RequestBody NuevoUsuario datos) {
        Rol rol = new Rol();
        rol.setNombre(datos.rol());
        Usuario usuario = servicio.crearUsuario(datos.nombres(), datos.apellidos(), datos.contraseña(), datos.correo(), rol);
        return ResponseEntity.status(HttpStatus.CREATED).body(Respuestas.usuario(usuario));
    }
}
