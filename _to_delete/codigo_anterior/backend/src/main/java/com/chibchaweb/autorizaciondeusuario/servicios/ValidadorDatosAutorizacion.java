package com.chibchaweb.autorizaciondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesDTO;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de las credenciales que llegan al iniciar sesión y al registrarse.
 *
 * <p>Forma parte de la capa de servicios: el servicio la consulta antes de tocar la base de datos, de modo
 * que los datos inválidos se rechazan sin hacer consultas.</p>
 */
@Component
public class ValidadorDatosAutorizacion {

    /** Longitud mínima de una contraseña nueva. */
    static final int LONGITUD_MINIMA_CONTRASEÑA = 8;

    /** Formato básico de correo: texto, una arroba, dominio y extensión, sin espacios. */
    private static final String PATRON_CORREO = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    /**
     * Comprueba que el inicio de sesión traiga un correo válido y una contraseña no vacía.
     *
     * @param usuario credenciales escritas por la persona
     * @return {@code true} si se puede intentar el inicio de sesión
     */
    public boolean esDatosInicioSesionValido(CredencialesDTO usuario) {
        return usuario != null
                && esCorreoValido(usuario.getCorreo())
                && usuario.getContraseña() != null && !usuario.getContraseña().isBlank();
    }

    /**
     * Comprueba que el registro traiga un correo válido y una contraseña de al menos 8 caracteres.
     *
     * @param usuario credenciales elegidas por la persona
     * @return {@code true} si se puede crear la cuenta
     */
    public boolean esDatosRegistroValido(CredencialesDTO usuario) {
        return usuario != null
                && esCorreoValido(usuario.getCorreo())
                && usuario.getContraseña() != null && usuario.getContraseña().length() >= LONGITUD_MINIMA_CONTRASEÑA;
    }

    /**
     * @param correo texto a revisar
     * @return {@code true} si el texto tiene formato de correo electrónico
     */
    public static boolean esCorreoValido(String correo) {
        return correo != null && correo.trim().matches(PATRON_CORREO);
    }
}
