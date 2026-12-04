package com.chibchaweb.autorizaciondeusuario.mapeo;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.autorizaciondeusuario.dtos.UsuarioDTO;
import org.springframework.stereotype.Component;

/**
 * Convierte la entidad {@link Usuario} en {@link UsuarioDTO}.
 *
 * <p>Es distinto de {@link UsuarioMapper}: aquel traduce filas de la base de datos a objetos del dominio,
 * mientras que este traduce objetos del dominio a los objetos que viajan a la interfaz. La conversión se
 * escribe a mano porque solo copia tres campos y así queda explícito que el hash de la contraseña no se
 * transfiere.</p>
 */
@Component
public class UsuarioConvertidor {

    /**
     * Crea el DTO de un usuario.
     *
     * @param usuario usuario del dominio; puede ser {@code null}
     * @return el DTO equivalente, o {@code null} si no se recibió usuario
     */
    public UsuarioDTO aDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        return new UsuarioDTO(usuario.getIdUsuario(), usuario.getCorreo(), usuario.getRol());
    }
}
