package com.chibchaweb.autorizaciondeusuario.dtos;

/**
 * Datos de acceso que escribe una persona en la interfaz: su correo y su contraseña en texto plano.
 *
 * <p>Se usa como entrada al iniciar sesión, al registrarse como cliente y cuando un administrador crea
 * un usuario, porque las tres operaciones reciben exactamente los mismos datos. La contraseña solo viaja
 * en este objeto hasta que el servicio la encripta; nunca se guarda tal como llega.</p>
 */
public class CredencialesDTO {

    /** Contraseña escrita por el usuario, sin encriptar. */
    private String contraseña;
    /** Correo electrónico con el que el usuario se identifica. */
    private String correo;

    /** Constructor vacío requerido por Jackson para crear el objeto a partir del JSON de la petición. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public CredencialesDTO() {
    }

    /**
     * Crea las credenciales con sus dos datos.
     *
     * @param correo     correo electrónico del usuario
     * @param contraseña contraseña en texto plano
     */
    public CredencialesDTO(String correo, String contraseña) {
        this.correo = correo;
        this.contraseña = contraseña;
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
