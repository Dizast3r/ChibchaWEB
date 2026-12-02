package com.chibchaweb.autorizaciondeusuario.dominio;

import com.chibchaweb.autorizaciondeusuario.mappers.RolMapper;
import com.chibchaweb.gestiondecliente.dominio.Cliente;

import java.util.UUID;
import java.util.Vector;

/**
 * Define el perfil de un usuario dentro del sistema y agrupa los permisos que tiene. Es cargado por RolMapper.
 */
public class Rol {

    /** Identificador único del rol. Rango: UUID válido. */
    private UUID idRol;
    /** Nombre del rol. Rango: Cliente, Técnico, Gestor de clientes, Gestor de empleados o Administrador. */
    private String nombre;
    /** Permisos asociados al rol (asociación -permisos del diagrama). Rango: colección de 0 o más objetos Permiso. */
    private Vector<Permiso> permisos = new Vector<>();

    public Rol() {
    }

    /** Devuelve el permiso ubicado en la posición indicada. */
    public Permiso getPermiso(int indice) {
        return permisos.get(indice);
    }

    /** Devuelve los permisos del rol. */
    public Vector<Permiso> getPermisos() {
        return permisos;
    }

    /**
     * Asigna un permiso al rol a partir del entero recibido: deja reservada la posición indicada con un
     * Permiso vacío (si aún no existe) para que luego se complete con getPermiso(indice).
     */
    public void setPermiso(int indice) {
        while (permisos.size() <= indice) {
            permisos.add(new Permiso());
        }
    }

    /** Asigna los permisos del rol. */
    public void setPermisos(Vector<Permiso> permisos) {
        this.permisos = permisos;
    }

    /** Devuelve el valor del atributo idRol. */
    public UUID getIdRol() {
        return idRol;
    }

    /** Asigna el valor del atributo idRol. */
    public void setIdRol(UUID idRol) {
        this.idRol = idRol;
    }

    /** Devuelve el valor del atributo nombre. */
    public String getNombre() {
        return nombre;
    }

    /** Asigna el valor del atributo nombre. */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
