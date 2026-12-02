package com.chibchaweb.gestiondeusuario;

import com.chibchaweb.autorizaciondeusuario.Rol;
import com.chibchaweb.autorizaciondeusuario.RolMapper;
import com.chibchaweb.autorizaciondeusuario.Usuario;
import com.chibchaweb.autorizaciondeusuario.UsuarioMapper;
import com.chibchaweb.infraestructura.HashContrasena;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de GestionUsuarioService. Coordina la validación con ValidadorDatosGestionUsuario y la
 * persistencia del usuario y su rol (UsuarioMapper y RolMapper, reutilizados del Módulo 1).
 */
@Service
public class GestionUsuarioServiceImp implements GestionUsuarioService {

    private final UsuarioMapper usuarioMapper;
    private final RolMapper rolMapper;
    private final ValidadorDatosGestionUsuario validador;

    public GestionUsuarioServiceImp(UsuarioMapper usuarioMapper, RolMapper rolMapper, ValidadorDatosGestionUsuario validador) {
        this.usuarioMapper = usuarioMapper;
        this.rolMapper = rolMapper;
        this.validador = validador;
    }

    /** UGST-02: valida que todos los campos estén registrados y crea el usuario con el rol elegido. */
    @Override
    @Transactional
    public Usuario crearUsuario(String nombres, String apellidos, String contraseña, String correo, Rol rol) {
        if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los nombres y los apellidos son obligatorios");
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo == null ? null : correo.trim().toLowerCase());
        usuario.setContraseñaHash(contraseña);
        usuario.setRol(rol);
        if (!validador.esDatosCreacionValido(usuario)) {
            throw new IllegalArgumentException("El correo, la contraseña (mínimo 8 caracteres) o el rol no son válidos");
        }
        Rol rolRegistrado = rolMapper.buscarRol(rol.getNombre());
        if (rolRegistrado == null) {
            throw new IllegalArgumentException("El rol " + rol.getNombre() + " no existe");
        }
        if (usuarioMapper.buscarPorCorreo(usuario.getCorreo()) != null) {
            throw new IllegalStateException("Ya existe un usuario con ese correo");
        }
        usuario.setRol(rolRegistrado);
        usuario.setContraseñaHash(HashContrasena.generar(contraseña));
        return usuarioMapper.crearUsuario(usuario);
    }
}
