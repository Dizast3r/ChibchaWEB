package com.chibchaweb.gestiondecliente.dtos;

import java.util.UUID;

/**
 * Datos de un cliente que se envían a la interfaz.
 *
 * <p>En lugar del objeto {@code Usuario} lleva solo el correo de su cuenta, y la tarjeta va como
 * {@link TarjetaCreditoDTO}, sin código de seguridad.</p>
 */
public class ClienteDTO {

    /** Apellidos del cliente. */
    private String apellidos;
    /** Cédula del cliente. */
    private String cedula;
    /** Correo de la cuenta del cliente. */
    private String correo;
    /** Dirección de contacto. */
    private String direccion;
    /** Identificador único del cliente. */
    private UUID idCliente;
    /** Nombres del cliente. */
    private String nombres;
    /** Tarjeta de crédito registrada; {@code null} si aún no tiene. */
    private TarjetaCreditoDTO tarjeta;
    /** Teléfono de contacto. */
    private String telefono;
    /** URL del sitio web del cliente. */
    private String urlSitioWeb;

    /** Constructor vacío requerido por Jackson. */
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public ClienteDTO() {
    }

    /** @return los apellidos */
    public String getApellidos() {
        return apellidos;
    }

    /** @param apellidos apellidos */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /** @return la cédula */
    public String getCedula() {
        return cedula;
    }

    /** @param cedula cédula */
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    /** @return el correo de la cuenta */
    public String getCorreo() {
        return correo;
    }

    /** @param correo correo de la cuenta */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** @return la dirección */
    public String getDireccion() {
        return direccion;
    }

    /** @param direccion dirección */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /** @return el identificador del cliente */
    public UUID getIdCliente() {
        return idCliente;
    }

    /** @param idCliente identificador del cliente */
    public void setIdCliente(UUID idCliente) {
        this.idCliente = idCliente;
    }

    /** @return los nombres */
    public String getNombres() {
        return nombres;
    }

    /** @param nombres nombres */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /** @return la tarjeta, o {@code null} */
    public TarjetaCreditoDTO getTarjeta() {
        return tarjeta;
    }

    /** @param tarjeta tarjeta */
    public void setTarjeta(TarjetaCreditoDTO tarjeta) {
        this.tarjeta = tarjeta;
    }

    /** @return el teléfono */
    public String getTelefono() {
        return telefono;
    }

    /** @param telefono teléfono */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /** @return la URL del sitio web */
    public String getUrlSitioWeb() {
        return urlSitioWeb;
    }

    /** @param urlSitioWeb URL del sitio web */
    public void setUrlSitioWeb(String urlSitioWeb) {
        this.urlSitioWeb = urlSitioWeb;
    }
}
