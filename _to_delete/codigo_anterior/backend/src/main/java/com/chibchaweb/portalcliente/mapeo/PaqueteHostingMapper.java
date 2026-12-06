package com.chibchaweb.portalcliente.mapeo;

import com.chibchaweb.portalcliente.dominio.PaqueteHosting;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de los paquetes de hosting (tabla {@code paquete_hosting}) mediante {@link JdbcTemplate}.
 */
@Component
public class PaqueteHostingMapper {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public PaqueteHostingMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param nombre nombre exacto del paquete (por ejemplo, "Chibcha Oro")
     * @return el paquete, o {@code null} si no existe
     */
    public PaqueteHosting buscarPaqueteHostingPorNombre(String nombre) {
        List<PaqueteHosting> encontrados = jdbc.query(
                "SELECT id_paquete_hosting, nombre, descripcion, precio FROM paquete_hosting WHERE nombre = ?", (rs, i) -> leer(rs), nombre);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** @return todos los paquetes, ordenados por nombre */
    public Vector<PaqueteHosting> buscarTodosLosPaquetesHosting() {
        return new Vector<>(jdbc.query("SELECT id_paquete_hosting, nombre, descripcion, precio FROM paquete_hosting ORDER BY nombre", (rs, i) -> leer(rs)));
    }

    /**
     * Construye un {@link PaqueteHosting} a partir de la fila actual.
     *
     * @param rs resultado posicionado en la fila
     * @return el paquete
     * @throws SQLException si falta alguna columna
     */
    static PaqueteHosting leer(ResultSet rs) throws SQLException {
        PaqueteHosting paquete = new PaqueteHosting();
        paquete.setIdPaqueteHosting(rs.getObject("id_paquete_hosting", UUID.class));
        paquete.setNombre(rs.getString("nombre"));
        paquete.setDescripcion(rs.getString("descripcion"));
        paquete.setPrecio(rs.getDouble("precio"));
        return paquete;
    }
}
