package com.chibchaweb.autorizaciondeusuario.dominio;


import java.util.UUID;

/**
 * Representa el acceso a un módulo del sistema que se le concede a un rol.
 */
public class Permiso {

    /** Identificador único del permiso. Rango: UUID válido. */
    private UUID idPermiso;
    /** Nombre del módulo al que se permite el acceso. Rango: Uno de los módulos del sistema (Portal de Cliente, Gestión de Clientes, Servicio Técnico, etc.). */
    private String moduloAccesible;

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public Permiso() {
    }

    /** Devuelve el valor del atributo idPermiso. */
    public UUID getIdPermiso() {
        return idPermiso;
    }

    /** Asigna el valor del atributo idPermiso. */
    public void setIdPermiso(UUID idPermiso) {
        this.idPermiso = idPermiso;
    }

    /** Devuelve el valor del atributo moduloAccesible. */
    public String getModuloAccesible() {
        return moduloAccesible;
    }

    /** Asigna el valor del atributo moduloAccesible. */
    public void setModuloAccesible(String moduloAccesible) {
        this.moduloAccesible = moduloAccesible;
    }
}
