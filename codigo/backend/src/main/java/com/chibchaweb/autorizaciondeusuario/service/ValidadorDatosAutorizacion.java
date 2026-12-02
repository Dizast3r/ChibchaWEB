package com.chibchaweb.autorizaciondeusuario.service;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;

import org.springframework.stereotype.Component;

/**
 * Verifica los datos que se ingresan al iniciar sesión y al registrarse. Valida objetos Usuario.
 * Antes de guardar, el atributo contraseñaHash todavía trae la contraseña escrita por el usuario; el
 * servicio la reemplaza por su hash después de validarla (RNF-4).
 */
@Component
public class ValidadorDatosAutorizacion {

    /** Valida correo y contraseña del inicio de sesión. */
    public boolean esDatosInicioSesionValido(Usuario usuario) {
        return usuario != null
                && esCorreoValido(usuario.getCorreo())
                && usuario.getContraseñaHash() != null && !usuario.getContraseñaHash().isBlank();
    }

    /** Valida los datos del formulario de registro. */
    public boolean esDatosRegistroValido(Usuario usuario) {
        return usuario != null
                && esCorreoValido(usuario.getCorreo())
                && usuario.getContraseñaHash() != null && usuario.getContraseñaHash().length() >= 8;
    }

    static boolean esCorreoValido(String correo) {
        return correo != null && correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }
}
