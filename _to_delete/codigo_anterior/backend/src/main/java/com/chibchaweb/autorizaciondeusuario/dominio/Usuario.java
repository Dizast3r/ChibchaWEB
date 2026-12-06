package com.chibchaweb.autorizaciondeusuario.dominio;


import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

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

    /** Codificador BCrypt de Spring Security: genera una sal aleatoria por contraseña y la guarda dentro del propio hash. */
    private static final BCryptPasswordEncoder CODIFICADOR = new BCryptPasswordEncoder();

    /** Constructor vacío; los datos se asignan con los métodos set. */
    public Usuario() {
    }

    /**
     * Encripta la contraseña recibida con BCrypt y guarda el resultado en contraseñaHash.
     * La contraseña en texto plano nunca se almacena.
     */
    public void encriptarContraseña(String contraseña) {
        this.contraseñaHash = CODIFICADOR.encode(contraseña);
    }

    /**
     * Indica si la contraseña recibida corresponde a la guardada en contraseñaHash.
     * Como BCrypt usa una sal aleatoria, no se puede volver a encriptar y comparar: se usa matches.
     */
    public boolean verificarContraseña(String contraseña) {
        return contraseña != null && contraseñaHash != null && CODIFICADOR.matches(contraseña, contraseñaHash);
    }

    /**
     * Devuelve el hash BCrypt de la contraseña. Se excluye del JSON para que nunca salga del servidor,
     * aunque un {@code Usuario} llegara a serializarse por error.
     */
    @JsonIgnore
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
