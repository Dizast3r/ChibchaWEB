package com.chibchaweb.autorizaciondeusuario.mappers;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que gestiona la persistencia de los usuarios mediante operaciones CRUD (tabla usuario). */
@Component
public class UsuarioMapper {

    private final JdbcTemplate jdbc;
    private final RolMapper rolMapper;

    public UsuarioMapper(JdbcTemplate jdbc, RolMapper rolMapper) {
        this.jdbc = jdbc;
        this.rolMapper = rolMapper;
    }

    /** Actualiza los datos de un usuario y devuelve el usuario actualizado. */
    public Usuario actualizarUsuario(Usuario usuario) {
        jdbc.update("UPDATE usuario SET correo = ?, contrasena_hash = ?, id_rol = ? WHERE id_usuario = ?",
                usuario.getCorreo(), usuario.getContraseñaHash(), usuario.getRol().getIdRol(), usuario.getIdUsuario());
        return usuario;
    }

    /** Busca el usuario registrado con ese correo (inicio de sesión); devuelve null si no existe. */
    public Usuario buscarPorCorreo(String correo) {
        List<Usuario> encontrados = jdbc.query(
                "SELECT u.id_usuario, u.correo, u.contrasena_hash, r.nombre AS rol FROM usuario u JOIN rol r ON r.id_rol = u.id_rol WHERE u.correo = ?",
                (rs, i) -> {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getObject("id_usuario", UUID.class));
                    u.setCorreo(rs.getString("correo"));
                    u.setContraseñaHash(rs.getString("contrasena_hash"));
                    u.setRol(rolMapper.buscarRol(rs.getString("rol")));
                    return u;
                }, correo);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** Registra un nuevo usuario y lo devuelve. */
    public Usuario crearUsuario(Usuario usuario) {
        if (usuario.getIdUsuario() == null) {
            usuario.setIdUsuario(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO usuario (id_usuario, id_rol, correo, contrasena_hash) VALUES (?, ?, ?, ?)",
                usuario.getIdUsuario(), usuario.getRol().getIdRol(), usuario.getCorreo(), usuario.getContraseñaHash());
        return usuario;
    }

    /** Elimina el usuario; devuelve true si se eliminó. */
    public boolean eliminarUsuario(UUID idUsuario) {
        return jdbc.update("DELETE FROM usuario WHERE id_usuario = ?", idUsuario) > 0;
    }
}
