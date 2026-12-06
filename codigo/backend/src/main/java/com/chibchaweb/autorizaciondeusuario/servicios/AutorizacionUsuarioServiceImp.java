package com.chibchaweb.autorizaciondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesInicioDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.UsuarioDTO;
import com.chibchaweb.autorizaciondeusuario.mapeo.RolMapper;
import com.chibchaweb.autorizaciondeusuario.mapeo.UsuarioMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación de {@link AutorizacionUsuarioService}.
 *
 * <p>Valida las credenciales con {@link ValidadorDatosAutorizacion}, lee y guarda usuarios con
 * {@link UsuarioMapper} y completa el rol con sus permisos mediante {@link RolMapper}. El usuario se
 * entrega como {@link UsuarioDTO}; la copia de atributos la hace {@link BeanUtils#copyProperties} de Spring,
 * que copia los atributos con el mismo nombre ({@code idUsuario}, {@code correo} y {@code rol}) y deja
 * fuera el hash de la contraseña porque el DTO no lo tiene.</p>
 */
@Service
public class AutorizacionUsuarioServiceImp implements AutorizacionUsuarioService {

    private final UsuarioMapper usuarioMapper;
    private final RolMapper rolMapper;
    private final ValidadorDatosAutorizacion validador;

    /**
     * @param usuarioMapper acceso a la tabla de usuarios
     * @param rolMapper     acceso a los roles y sus permisos
     * @param validador     reglas de validación de las credenciales
     */
    public AutorizacionUsuarioServiceImp(UsuarioMapper usuarioMapper, RolMapper rolMapper, ValidadorDatosAutorizacion validador) {
        this.usuarioMapper = usuarioMapper;
        this.rolMapper = rolMapper;
        this.validador = validador;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException si falta el correo o la contraseña, o el correo no tiene formato válido
     */
    @Override
    public UsuarioDTO iniciarSesion(CredencialesInicioDTO credencialesInicio) {
        if (!validador.esDatosInicioSesionValido(credencialesInicio)) {
            throw new IllegalArgumentException("Faltan datos de inicio de sesión o el correo no es válido");
        }
        // Los correos se guardan sin espacios y en minúsculas.
        Usuario usuario = usuarioMapper.buscarPorCorreo(credencialesInicio.getCorreo().trim().toLowerCase());
        if (usuario == null || !usuario.verificarContraseña(credencialesInicio.getContraseña())) {
            return null;
        }
        // El mapper solo trae el nombre del rol; los permisos se cargan aquí para que la interfaz
        // sepa a qué módulos puede entrar el usuario.
        usuario.setRol(rolMapper.buscarRol(usuario.getRol().getNombre()));
        UsuarioDTO usuarioDTO = new UsuarioDTO();
        BeanUtils.copyProperties(usuario, usuarioDTO);
        return usuarioDTO;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException si el correo no es válido o la contraseña tiene menos de 8 caracteres
     */
    @Override
    @Transactional
    public boolean registrarUsuarioCliente(CredencialesRegistroDTO credencialesRegistro) {
        if (!validador.esDatosRegistroValido(credencialesRegistro)) {
            throw new IllegalArgumentException("El correo no es válido o la contraseña tiene menos de 8 caracteres");
        }
        String correo = credencialesRegistro.getCorreo().trim().toLowerCase();
        if (usuarioMapper.buscarPorCorreo(correo) != null) {
            return false;
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.encriptarContraseña(credencialesRegistro.getContraseña());
        usuario.setRol(rolMapper.buscarRol("Cliente"));
        return usuarioMapper.crearUsuario(usuario) != null;
    }
}
