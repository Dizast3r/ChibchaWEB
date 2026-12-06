package com.chibchaweb.autorizaciondeusuario.mapeo;

import com.chibchaweb.autorizaciondeusuario.dominio.Rol;
import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de los usuarios (tabla {@code usuario}) mediante {@link JdbcTemplate}.
 *
 * <p>Al leer un usuario solo carga el identificador y el nombre de su rol. Completar el rol con sus
 * permisos es responsabilidad del servicio, que para eso usa {@link RolMapper}; así este mapper no
 * depende de otro mapper.</p>
 */
@Component
public class UsuarioMapper {

    private static final String SELECCION = "SELECT u.id_usuario, u.correo, u.contrasena_hash, r.id_rol, r.nombre AS nombre_rol "
            + "FROM usuario u JOIN rol r ON r.id_rol = u.id_rol ";

    private final JdbcTemplate jdbc;

    /**
     * @param jdbc plantilla JDBC configurada por Spring Boot con la conexión a PostgreSQL
     */
    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public UsuarioMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Guarda los cambios de un usuario existente.
     *
     * @param usuario usuario con los datos nuevos; debe tener identificador y rol
     * @return el mismo usuario si se actualizó una fila, o {@code null} si no existía
     */
    public Usuario actualizarUsuario(Usuario usuario) {
        int filas = jdbc.update("UPDATE usuario SET correo = ?, contrasena_hash = ?, id_rol = ? WHERE id_usuario = ?",
                usuario.getCorreo(), usuario.getContraseñaHash(), usuario.getRol().getIdRol(), usuario.getIdUsuario());
        return filas == 1 ? usuario : null;
    }

    /**
     * Busca un usuario por su correo.
     *
     * @param correo correo exacto, ya normalizado en minúsculas
     * @return el usuario con su rol (sin permisos), o {@code null} si no existe
     */
    public Usuario buscarPorCorreo(String correo) {
        List<Usuario> encontrados = jdbc.query(SELECCION + "WHERE u.correo = ?", (rs, i) -> convertirFila(rs), correo);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /**
     * Inserta un usuario nuevo. Si no trae identificador se le asigna uno aleatorio.
     *
     * @param usuario usuario con correo, hash de contraseña y rol
     * @return el usuario guardado, ya con su identificador
     */
    public Usuario crearUsuario(Usuario usuario) {
        if (usuario.getIdUsuario() == null) {
            usuario.setIdUsuario(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO usuario (id_usuario, id_rol, correo, contrasena_hash) VALUES (?, ?, ?, ?)",
                usuario.getIdUsuario(), usuario.getRol().getIdRol(), usuario.getCorreo(), usuario.getContraseñaHash());
        return usuario;
    }

    /**
     * Elimina un usuario.
     *
     * @param idUsuario identificador del usuario
     * @return {@code true} si se eliminó una fila
     */
    public boolean eliminarUsuario(UUID idUsuario) {
        return jdbc.update("DELETE FROM usuario WHERE id_usuario = ?", idUsuario) > 0;
    }

    /** Construye un {@link Usuario} a partir de la fila actual del resultado de {@link #SELECCION}. */
    private Usuario convertirFila(ResultSet rs) throws SQLException {
        Rol rol = new Rol();
        rol.setIdRol(rs.getObject("id_rol", UUID.class));
        rol.setNombre(rs.getString("nombre_rol"));
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getObject("id_usuario", UUID.class));
        usuario.setCorreo(rs.getString("correo"));
        usuario.setContraseñaHash(rs.getString("contrasena_hash"));
        usuario.setRol(rol);
        return usuario;
    }
}
