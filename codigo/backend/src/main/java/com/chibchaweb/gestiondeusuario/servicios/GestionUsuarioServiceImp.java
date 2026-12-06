package com.chibchaweb.gestiondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dominio.Rol;
import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import com.chibchaweb.autorizaciondeusuario.mapeo.RolMapper;
import com.chibchaweb.autorizaciondeusuario.mapeo.UsuarioMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link GestionUsuarioService}.
 *
 * <p>Este módulo no tiene clases de dominio ni mappers propios: reutiliza {@code Usuario}, {@code Rol},
 * {@link UsuarioMapper} y {@link RolMapper} del módulo de autorización.</p>
 */
@Service
public class GestionUsuarioServiceImp implements GestionUsuarioService {

    private final UsuarioMapper usuarioMapper;
    private final RolMapper rolMapper;
    private final ValidadorDatosGestionUsuario validador;

    /**
     * @param usuarioMapper acceso a la tabla de usuarios
     * @param rolMapper     acceso a los roles
     * @param validador     reglas de validación de la cuenta nueva
     */
    public GestionUsuarioServiceImp(UsuarioMapper usuarioMapper, RolMapper rolMapper, ValidadorDatosGestionUsuario validador) {
        this.usuarioMapper = usuarioMapper;
        this.rolMapper = rolMapper;
        this.validador = validador;
    }

    @Override
    @Transactional
    public boolean crearUsuario(CredencialesRegistroDTO credencialesCreacion) {
        if (!validador.esDatosCreacionValido(credencialesCreacion)) {
            throw new IllegalArgumentException("El correo, la contraseña (mínimo 8 caracteres) o el rol no son válidos");
        }
        Rol rol = rolMapper.buscarRol(credencialesCreacion.getNombreRol().trim());
        if (rol == null) {
            throw new IllegalArgumentException("El rol " + credencialesCreacion.getNombreRol() + " no existe");
        }
        String correo = credencialesCreacion.getCorreo().trim().toLowerCase();
        if (usuarioMapper.buscarPorCorreo(correo) != null) {
            throw new IllegalStateException("Ya existe un usuario con ese correo");
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setRol(rol);
        usuario.encriptarContraseña(credencialesCreacion.getContraseña());
        return usuarioMapper.crearUsuario(usuario) != null;
    }
}
