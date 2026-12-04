package com.chibchaweb.gestiondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesDTO;

/**
 * Fachada del módulo de gestión de usuarios, con el que el administrador crea cuentas para el personal.
 */
public interface GestionUsuarioService {

    /**
     * Crea la cuenta de un empleado con el rol que eligió el administrador.
     *
     * @param credencialesCreacion correo y contraseña de la cuenta nueva
     * @param nombreRol            nombre del rol que tendrá la cuenta (por ejemplo, "Técnico")
     * @return {@code true} si la cuenta quedó guardada
     * @throws IllegalArgumentException si algún dato no es válido o el rol no existe
     * @throws IllegalStateException    si ya hay una cuenta con ese correo
     */
    boolean crearUsuario(CredencialesDTO credencialesCreacion, String nombreRol);
}
