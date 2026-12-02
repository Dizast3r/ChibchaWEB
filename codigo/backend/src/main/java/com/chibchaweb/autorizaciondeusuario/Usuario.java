package com.chibchaweb.autorizaciondeusuario;

import java.util.UUID;

/**
 * Entidad que representa a una persona registrada en ChibchaWeb (cliente, empleado, técnico o gestor). Guarda sus datos de acceso y el rol que define qué puede hacer. Cliente y Empleado se vinculan con su usuario mediante la asociación -usuario.
 */
public class Usuario {

    /** Hash de la contraseña de acceso (no se almacena la contraseña en texto plano). Rango: Texto no vacío. */
    private String contraseñaHash;
    /** Correo electrónico, usado para iniciar sesión. Rango: Formato válido de correo (usuario@dominio). */
    private String correo;
    /** Identificador único del usuario. Rango: UUID válido. */
    private UUID idUsuario;
    /** Rol asignado al usuario. Rango: Referencia a un objeto Rol existente (no nula). */
    private Rol rol;

    public Usuario() {
    }

    /** Devuelve el valor del atributo contraseñaHash. */
    public String getContraseñaHash() {
        return contraseñaHash;
    }

    /** Asigna el valor del atributo contraseñaHash. */
    public void setContraseñaHash(String contraseñaHash) {
        this.contraseñaHash = contraseñaHash;
    }

    /** Devuelve el valor del atributo correo. */
    public String getCorreo() {
        return correo;
    }

    /** Asigna el valor del atributo correo. */
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    /** Devuelve el valor del atributo idUsuario. */
    public UUID getIdUsuario() {
        return idUsuario;
    }

    /** Asigna el valor del atributo idUsuario. */
    public void setIdUsuario(UUID idUsuario) {
        this.idUsuario = idUsuario;
    }

    /** Devuelve el valor del atributo rol. */
    public Rol getRol() {
        return rol;
    }

    /** Asigna el valor del atributo rol. */
    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
