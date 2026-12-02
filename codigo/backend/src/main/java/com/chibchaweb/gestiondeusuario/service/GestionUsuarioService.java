package com.chibchaweb.gestiondeusuario.service;

import com.chibchaweb.autorizaciondeusuario.dominio.Rol;
import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;

/** Contrato del servicio de gestión de usuarios: creación de una cuenta de usuario con el rol indicado. */
public interface GestionUsuarioService {

    /** Valida los datos de creación y registra un usuario con el rol asignado; devuelve el usuario creado. */
    Usuario crearUsuario(String contraseña, String correo, Rol rol);
}
