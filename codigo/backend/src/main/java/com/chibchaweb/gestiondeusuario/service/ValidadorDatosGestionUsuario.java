package com.chibchaweb.gestiondeusuario.service;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import org.springframework.stereotype.Component;

/**
 * Verifica que los datos ingresados al crear un usuario sean válidos. Valida objetos Usuario. Antes de guardar,
 * el atributo contraseñaHash trae la contraseña escrita; el servicio la reemplaza por su hash (RNF-4).
 */
@Component
public class ValidadorDatosGestionUsuario {

    /** Valida los datos de creación del usuario. */
    public boolean esDatosCreacionValido(Usuario usuario) {
        return usuario != null
                && usuario.getCorreo() != null && usuario.getCorreo().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                && usuario.getContraseñaHash() != null && usuario.getContraseñaHash().length() >= 8
                && usuario.getRol() != null && usuario.getRol().getNombre() != null && !usuario.getRol().getNombre().isBlank();
    }
}
