package com.chibchaweb.gestiondecliente.mappers;

import com.chibchaweb.gestiondecliente.dominio.PaqueteHosting;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que carga los paquetes de hosting disponibles (tabla paquete_hosting). */
@Component
public class PaqueteHostingMapper {

    private final JdbcTemplate jdbc;

    public PaqueteHostingMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Busca el paquete de hosting con ese nombre; devuelve null si no existe. */
    public PaqueteHosting buscarPaqueteHostingPorNombre(String nombre) {
        List<PaqueteHosting> encontrados = jdbc.query(
                "SELECT id_paquete_hosting, nombre, descripcion, precio FROM paquete_hosting WHERE nombre = ?", (rs, i) -> leer(rs), nombre);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** Devuelve todos los paquetes de hosting disponibles. */
    public Vector<PaqueteHosting> buscarTodosLosPaquetesHosting() {
        return new Vector<>(jdbc.query("SELECT id_paquete_hosting, nombre, descripcion, precio FROM paquete_hosting ORDER BY nombre", (rs, i) -> leer(rs)));
    }

    static PaqueteHosting leer(ResultSet rs) throws SQLException {
        PaqueteHosting paquete = new PaqueteHosting();
        paquete.setIdPaqueteHosting(rs.getObject("id_paquete_hosting", UUID.class));
        paquete.setNombre(rs.getString("nombre"));
        paquete.setDescripcion(rs.getString("descripcion"));
        paquete.setPrecio(rs.getDouble("precio"));
        return paquete;
    }
}
