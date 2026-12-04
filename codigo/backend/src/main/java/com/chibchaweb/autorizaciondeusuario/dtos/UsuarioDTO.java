package com.chibchaweb.autorizaciondeusuario.dtos;

import com.chibchaweb.autorizaciondeusuario.dominio.Rol;
import java.util.UUID;

/**
 * Información del usuario que el servicio entrega a la interfaz después de iniciar sesión.
 *
 * <p>A diferencia de la entidad {@code Usuario}, no incluye el hash de la contraseña, de modo que nunca
 * sale del servidor. Incluye el rol completo con sus permisos, que la interfaz usa para decidir a qué
 * módulos puede entrar la persona.</p>
 */
public class UsuarioDTO {

    /** Correo electrónico del usuario. */
    private String correo;
    /** Identificador único del usuario. */
    private UUID idUsuario;
    /** Rol del usuario con los permisos (módulos) a los que tiene acceso. */
    private Rol rol;

    /** Constructor vacío requerido por Jackson. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public UsuarioDTO() {
    }

    /**
     * Crea el DTO con todos sus datos.
     *
     * @param idUsuario identificador del usuario
     * @param correo    correo electrónico
     * @param rol       rol con sus permisos
     */
    public UsuarioDTO(UUID idUsuario, String correo, Rol rol) {
        this.idUsuario = idUsuario;
        this.correo = correo;
        this.rol = rol;
    }

    /** @return el correo electrónico */
    public String getCorreo() {
        return correo;
    }

    /** @param correo correo electrónico */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** @return el identificador del usuario */
    public UUID getIdUsuario() {
        return idUsuario;
    }

    /** @param idUsuario identificador del usuario */
    public void setIdUsuario(UUID idUsuario) {
        this.idUsuario = idUsuario;
    }

    /** @return el rol con sus permisos */
    public Rol getRol() {
        return rol;
    }

    /** @param rol rol con sus permisos */
    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
