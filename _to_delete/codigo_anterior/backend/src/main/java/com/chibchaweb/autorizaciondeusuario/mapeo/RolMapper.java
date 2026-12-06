package com.chibchaweb.autorizaciondeusuario.mapeo;

import com.chibchaweb.autorizaciondeusuario.dominio.Rol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que carga los roles registrados en el sistema, con sus permisos (tablas rol, permiso y rol_permiso). */
@Component
public class RolMapper {

    private static final String CONSULTA = "SELECT r.id_rol, r.nombre, p.id_permiso, p.modulo_accesible FROM rol r "
            + "LEFT JOIN rol_permiso rp ON rp.id_rol = r.id_rol LEFT JOIN permiso p ON p.id_permiso = rp.id_permiso ";

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public RolMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Busca y devuelve el rol con ese nombre, con sus permisos; null si no existe. */
    public Rol buscarRol(String nombreRol) {
        Vector<Rol> roles = cargar(CONSULTA + "WHERE r.nombre = ? ORDER BY p.modulo_accesible", nombreRol);
        return roles.isEmpty() ? null : roles.get(0);
    }

    /** Devuelve todos los roles registrados. */
    public Vector<Rol> buscarTodoslosRoles() {
        return cargar(CONSULTA + "ORDER BY r.nombre, p.modulo_accesible");
    }

    private Vector<Rol> cargar(String sql, Object... parametros) {
        Map<UUID, Rol> roles = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            UUID idRol = rs.getObject("id_rol", UUID.class);
            Rol rol = roles.computeIfAbsent(idRol, id -> {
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
        }, parametros);
        return new Vector<>(roles.values());
    }
}
