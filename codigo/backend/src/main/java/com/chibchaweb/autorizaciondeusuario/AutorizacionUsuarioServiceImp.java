package com.chibchaweb.autorizaciondeusuario;

import com.chibchaweb.infraestructura.HashContrasena;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de AutorizacionUsuarioService. Coordina la validación de los datos con
 * ValidadorDatosAutorizacion y la persistencia de los usuarios (UsuarioMapper y RolMapper).
 */
@Service
public class AutorizacionUsuarioServiceImp implements AutorizacionUsuarioService {

    private final UsuarioMapper usuarioMapper;
    private final RolMapper rolMapper;
    private final ValidadorDatosAutorizacion validador;

    public AutorizacionUsuarioServiceImp(UsuarioMapper usuarioMapper, RolMapper rolMapper, ValidadorDatosAutorizacion validador) {
        this.usuarioMapper = usuarioMapper;
        this.rolMapper = rolMapper;
        this.validador = validador;
    }

    /** AUTH-03: valida los campos, busca las credenciales y devuelve el usuario con su rol y permisos. */
    @Override
    public Usuario iniciarSesion(String correo, String contraseña) {
        Usuario datos = new Usuario();
        datos.setCorreo(correo);
        datos.setContraseñaHash(contraseña);
        if (!validador.esDatosInicioSesionValido(datos)) {
            throw new IllegalArgumentException("Faltan datos de inicio de sesión o el correo no es válido");
        }
        Usuario usuario = usuarioMapper.buscarPorCorreo(correo.trim().toLowerCase());
        if (usuario == null || !HashContrasena.coincide(contraseña, usuario.getContraseñaHash())) {
            return null;
        }
        return usuario;
    }

    /** AUTH-02: registra un usuario nuevo con rol = CLIENTE. */
    @Override
    @Transactional
    public boolean registrarUsuarioCliente(String nombres, String apellidos, String correo, String contraseña) {
        if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank()) {
            throw new IllegalArgumentException("Los nombres y los apellidos son obligatorios");
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo == null ? null : correo.trim().toLowerCase());
        usuario.setContraseñaHash(contraseña);
        if (!validador.esDatosRegistroValido(usuario)) {
            throw new IllegalArgumentException("El correo no es válido o la contraseña tiene menos de 8 caracteres");
        }
        if (usuarioMapper.buscarPorCorreo(usuario.getCorreo()) != null) {
            return false;
        }
        usuario.setContraseñaHash(HashContrasena.generar(contraseña));
        usuario.setRol(rolMapper.buscarRol("Cliente"));
        return usuarioMapper.crearUsuario(usuario) != null;
    }
}
