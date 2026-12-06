package com.chibchaweb.autorizaciondeusuario.dtos;

/**
 * Datos de una cuenta nueva: correo, contraseña en texto plano y nombre del rol.
 *
 * <p>Lo usan el registro de clientes y la creación de usuarios por el administrador. En el registro de
 * clientes el rol siempre es "Cliente", así que {@code nombreRol} se ignora; en la creación de usuarios es
 * el rol que eligió el administrador. La contraseña se encripta antes de guardarse.</p>
 */
public class CredencialesRegistroDTO {

    /** Contraseña elegida, sin encriptar. */
    private String contraseña;
    /** Correo electrónico de la cuenta nueva. */
    private String correo;
    /** Nombre del rol de la cuenta (por ejemplo, "Técnico"). */
    private String nombreRol;

    /** Constructor vacío requerido por Jackson para crear el objeto a partir del JSON de la petición. */
    public CredencialesRegistroDTO() {
    }

    /** @return la contraseña en texto plano */
    public String getContraseña() {
        return contraseña;
    }

    /** @param contraseña contraseña en texto plano */
    public void setContraseña(String contraseña) {
        this.contraseña = contraseña;
    }

    /** @return el correo electrónico */
    public String getCorreo() {
        return correo;
    }

    /** @param correo correo electrónico */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** @return el nombre del rol */
    public String getNombreRol() {
        return nombreRol;
    }

    /** @param nombreRol nombre del rol */
    public void setNombreRol(String nombreRol) {
        this.nombreRol = nombreRol;
    }
}
