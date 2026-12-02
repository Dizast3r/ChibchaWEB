package com.chibchaweb.autorizaciondeusuario;

/** Contrato de los servicios de autorización del sistema: inicio de sesión y registro de un usuario con rol cliente. */
public interface AutorizacionUsuarioService {

    /** Valida los datos de inicio de sesión y devuelve el usuario autenticado (null si las credenciales no existen). */
    Usuario iniciarSesion(String correo, String contraseña);

    /** Valida los datos de registro y crea un usuario con rol cliente; devuelve true si se registró. */
    boolean registrarUsuarioCliente(String nombres, String apellidos, String correo, String contraseña);
}
