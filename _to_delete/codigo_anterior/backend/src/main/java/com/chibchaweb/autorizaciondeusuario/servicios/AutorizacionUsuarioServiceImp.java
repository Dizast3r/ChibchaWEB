package com.chibchaweb.autorizaciondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.UsuarioDTO;
import com.chibchaweb.autorizaciondeusuario.mapeo.RolMapper;
import com.chibchaweb.autorizaciondeusuario.mapeo.UsuarioConvertidor;
import com.chibchaweb.autorizaciondeusuario.mapeo.UsuarioMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link AutorizacionUsuarioService}.
 *
 * <p>Valida las credenciales con {@link ValidadorDatosAutorizacion}, lee y guarda usuarios con
 * {@link UsuarioMapper}, completa el rol con sus permisos mediante {@link RolMapper} y entrega el
 * resultado como {@link UsuarioDTO} para no exponer la entidad ni el hash de la contraseña.</p>
 */
@Service
public class AutorizacionUsuarioServiceImp implements AutorizacionUsuarioService {

    /** Nombre del rol que reciben las personas que se registran por su cuenta. */
    private static final String ROL_CLIENTE = "Cliente";

    private final UsuarioMapper usuarioMapper;
    private final RolMapper rolMapper;
    private final ValidadorDatosAutorizacion validador;
    private final UsuarioConvertidor convertidor;

    /**
     * @param usuarioMapper acceso a la tabla de usuarios
     * @param rolMapper     acceso a los roles y sus permisos
     * @param validador     reglas de validación de las credenciales
     * @param convertidor   conversión de usuario a DTO
     */
    public AutorizacionUsuarioServiceImp(UsuarioMapper usuarioMapper, RolMapper rolMapper,
            ValidadorDatosAutorizacion validador, UsuarioConvertidor convertidor) {
        this.usuarioMapper = usuarioMapper;
        this.rolMapper = rolMapper;
        this.validador = validador;
        this.convertidor = convertidor;
    }

    @Override
    public UsuarioDTO iniciarSesion(CredencialesDTO credencialesInicio) {
        if (!validador.esDatosInicioSesionValido(credencialesInicio)) {
            throw new IllegalArgumentException("Faltan datos de inicio de sesión o el correo no es válido");
        }
        Usuario usuario = usuarioMapper.buscarPorCorreo(normalizar(credencialesInicio.getCorreo()));
        if (usuario == null || !usuario.verificarContraseña(credencialesInicio.getContraseña())) {
            return null;
        }
        // El mapper solo trae el nombre del rol; los permisos se cargan aquí para que la interfaz
        // sepa a qué módulos puede entrar el usuario.
        usuario.setRol(rolMapper.buscarRol(usuario.getRol().getNombre()));
        return convertidor.aDTO(usuario);
    }

    @Override
    @Transactional
    public boolean registrarUsuarioCliente(CredencialesDTO credencialesRegistro) {
        if (!validador.esDatosRegistroValido(credencialesRegistro)) {
            throw new IllegalArgumentException("El correo no es válido o la contraseña tiene menos de 8 caracteres");
        }
        String correo = normalizar(credencialesRegistro.getCorreo());
        if (usuarioMapper.buscarPorCorreo(correo) != null) {
            return false;
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.encriptarContraseña(credencialesRegistro.getContraseña());
        usuario.setRol(rolMapper.buscarRol(ROL_CLIENTE));
        return usuarioMapper.crearUsuario(usuario) != null;
    }

    /** Los correos se guardan sin espacios y en minúsculas para que la búsqueda no dependa de cómo se escribieron. */
    private static String normalizar(String correo) {
        return correo.trim().toLowerCase();
    }
}
