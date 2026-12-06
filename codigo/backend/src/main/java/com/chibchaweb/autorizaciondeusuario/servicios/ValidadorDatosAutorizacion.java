package com.chibchaweb.autorizaciondeusuario.servicios;

import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesInicioDTO;
import com.chibchaweb.autorizaciondeusuario.dtos.CredencialesRegistroDTO;
import org.springframework.stereotype.Component;

/**
 * Reglas de validación de las credenciales que llegan al iniciar sesión y al registrarse.
 *
 * <p>Forma parte de la capa de servicios: el servicio la consulta antes de tocar la base de datos, de modo
 * que los datos inválidos se rechazan sin hacer consultas. El correo debe tener texto, una arroba, un
 * dominio y una extensión, sin espacios.</p>
 */
@Component
public class ValidadorDatosAutorizacion {

    /**
     * Comprueba que el inicio de sesión traiga un correo válido y una contraseña no vacía.
     *
     * @param usuario credenciales escritas por la persona
     * @return {@code true} si se puede intentar el inicio de sesión
     */
    public boolean esDatosInicioSesionValido(CredencialesInicioDTO usuario) {
        return usuario != null
                && usuario.getCorreo() != null && usuario.getCorreo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                && usuario.getContraseña() != null && !usuario.getContraseña().isBlank();
    }

    /**
     * Comprueba que el registro traiga un correo válido y una contraseña de al menos 8 caracteres.
     *
     * @param usuario credenciales elegidas por la persona
     * @return {@code true} si se puede crear la cuenta
     */
    public boolean esDatosRegistroValido(CredencialesRegistroDTO usuario) {
        return usuario != null
                && usuario.getCorreo() != null && usuario.getCorreo().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                && usuario.getContraseña() != null && usuario.getContraseña().length() >= 8;
    }
}
