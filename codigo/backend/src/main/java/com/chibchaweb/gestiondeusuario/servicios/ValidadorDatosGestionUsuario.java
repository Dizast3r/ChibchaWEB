package com.chibchaweb.gestiondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesDTO;
import com.chibchaweb.autorizaciondeusuario.servicios.ValidadorDatosAutorizacion;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de una cuenta nueva creada por el administrador.
 */
@Component
public class ValidadorDatosGestionUsuario {

    /** Longitud mínima de la contraseña de una cuenta nueva. */
    private static final int LONGITUD_MINIMA_CONTRASEÑA = 8;

    /**
     * Comprueba que el correo tenga formato válido y la contraseña al menos 8 caracteres.
     *
     * @param credencialesCreacion datos escritos por el administrador
     * @return {@code true} si los datos son válidos
     */
    public boolean esDatosCreacionValido(CredencialesDTO credencialesCreacion) {
        return credencialesCreacion != null
                && ValidadorDatosAutorizacion.esCorreoValido(credencialesCreacion.getCorreo())
                && credencialesCreacion.getContraseña() != null
                && credencialesCreacion.getContraseña().length() >= LONGITUD_MINIMA_CONTRASEÑA;
    }
}
