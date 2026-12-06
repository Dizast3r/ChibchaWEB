package com.chibchaweb.gestiondeusuario.controladores;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesDTO;
import com.chibchaweb.comun.Mensaje;
import com.chibchaweb.gestiondeusuario.servicios.GestionUsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expone por HTTP la creación de cuentas de usuario para el personal.
 */
@RestController
@RequestMapping("/api/gestion-usuarios")
public class GestionUsuarioController {

    /**
     * Cuerpo de la petición: las credenciales de la cuenta más el rol elegido en el formulario.
     *
     * @param correo     correo de la cuenta
     * @param contraseña contraseña inicial
     * @param rol        nombre del rol
     */
    record NuevoUsuario(String correo, String contraseña, String rol) { }

    private final GestionUsuarioService servicio;

    /** @param servicio fachada del módulo de gestión de usuarios */
    public GestionUsuarioController(GestionUsuarioService servicio) {
        this.servicio = servicio;
    }

    /**
     * Crea una cuenta.
     *
     * @param datos correo, contraseña y rol
     * @return 201 si se creó; 400 o 409 (vía {@code ManejadorErrores}) si no
     */
    @PostMapping("/usuarios")
    public ResponseEntity<Mensaje> crearUsuario(@RequestBody NuevoUsuario datos) {
        servicio.crearUsuario(new CredencialesDTO(datos.correo(), datos.contraseña()), datos.rol());
        return ResponseEntity.status(HttpStatus.CREATED).body(new Mensaje("Usuario creado"));
    }
}
