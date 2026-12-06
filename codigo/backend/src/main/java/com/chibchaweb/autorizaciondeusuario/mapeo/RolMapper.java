package com.chibchaweb.autorizaciondeusuario.mapeo;

import com.chibchaweb.autorizaciondeusuario.dominio.Rol;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de los roles con sus permisos (tablas {@code rol}, {@code permiso} y {@code rol_permiso})
 * mediante {@link JdbcTemplate}.
 */
@Component
public class RolMapper {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public RolMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param nombreRol nombre exacto del rol (por ejemplo, "Cliente")
     * @return el rol con sus permisos, o {@code null} si no existe
     */
    public Rol buscarRol(String nombreRol) {
        Vector<Rol> roles = buscarTodoslosRoles();
        for (Rol rol : roles) {
            if (rol.getNombre().equals(nombreRol)) {
                return rol;
            }
        }
        return null;
    }

    /**
     * Lee todos los roles. Como un rol tiene varios permisos, la consulta devuelve una fila por permiso y
     * las filas del mismo rol se agrupan en un solo objeto.
     *
     * @return todos los roles con sus permisos, ordenados por nombre
     */
    public Vector<Rol> buscarTodoslosRoles() {
        Map<UUID, Rol> roles = new LinkedHashMap<>();
        jdbc.query("SELECT r.id_rol, r.nombre, p.id_permiso, p.modulo_accesible FROM rol r "
                + "LEFT JOIN rol_permiso rp ON rp.id_rol = r.id_rol LEFT JOIN permiso p ON p.id_permiso = rp.id_permiso "
                + "ORDER BY r.nombre, p.modulo_accesible", rs -> {
                    Rol rol = roles.computeIfAbsent(rs.getObject("id_rol", UUID.class), id -> {
                        Rol nuevo = new Rol();
                        nuevo.setIdRol(id);
                        return nuevo;
                    });
                    rol.setNombre(rs.getString("nombre"));
                    UUID idPermiso = rs.getObject("id_permiso", UUID.class);
                    if (idPermiso != null) {
                        int indice = rol.getPermisos().size();
                        rol.setPermiso(indice);
                        rol.getPermiso(indice).setIdPermiso(idPermiso);
                        rol.getPermiso(indice).setModuloAccesible(rs.getString("modulo_accesible"));
                    }
                });
        return new Vector<>(roles.values());
    }
}
