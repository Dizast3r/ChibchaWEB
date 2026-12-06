package com.chibchaweb.autorizaciondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesInicioDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.UsuarioDTO;

/**
 * Fachada del módulo de autorización: es lo único que los controladores conocen de este módulo.
 */
public interface AutorizacionUsuarioService {

    /**
     * Comprueba las credenciales de una persona.
     *
     * @param credencialesInicio correo y contraseña escritos en la pantalla de inicio de sesión
     * @return los datos del usuario con su rol y permisos, o {@code null} si el correo no existe o la
     *         contraseña no coincide
     * @throws IllegalArgumentException si falta algún dato o el correo no tiene un formato válido
     */
    UsuarioDTO iniciarSesion(CredencialesInicioDTO credencialesInicio);

    /**
     * Crea la cuenta de una persona nueva con el rol Cliente.
     *
     * @param credencialesRegistro correo y contraseña elegidos por la persona
     * @return {@code true} si se creó la cuenta, {@code false} si ya había una cuenta con ese correo
     * @throws IllegalArgumentException si el correo no es válido o la contraseña tiene menos de 8 caracteres
     */
    boolean registrarUsuarioCliente(CredencialesRegistroDTO credencialesRegistro);
}
