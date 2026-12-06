package com.chibchaweb.autorizaciondeusuario.dtos;

/**
 * Datos con los que una persona inicia sesión: su correo y su contraseña en texto plano. La contraseña
 * solo viaja en este objeto hasta que se compara con el hash guardado; nunca se guarda tal como llega.
 */
public class CredencialesInicioDTO {

    /** Contraseña escrita por el usuario, sin encriptar. */
    private String contraseña;
    /** Correo electrónico con el que el usuario se identifica. */
    private String correo;

    /** Constructor vacío requerido por Jackson para crear el objeto a partir del JSON de la petición. */
    public CredencialesInicioDTO() {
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
}
