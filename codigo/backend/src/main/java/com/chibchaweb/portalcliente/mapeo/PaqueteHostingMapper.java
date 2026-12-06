package com.chibchaweb.portalcliente.mapeo;

import com.chibchaweb.portalcliente.dominio.PaqueteHosting;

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
    public PaqueteHostingMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param nombre nombre exacto del paquete (por ejemplo, "Chibcha Oro")
     * @return el paquete, o {@code null} si no existe
     */
    public PaqueteHosting buscarPaqueteHostingPorNombre(String nombre) {
        for (PaqueteHosting paquete : buscarTodosLosPaquetesHosting()) {
            if (paquete.getNombre().equals(nombre)) {
                return paquete;
            }
        }
        return null;
    }

    /** @return todos los paquetes, ordenados por nombre */
    public Vector<PaqueteHosting> buscarTodosLosPaquetesHosting() {
        return new Vector<>(jdbc.query("SELECT id_paquete_hosting, nombre, descripcion, precio FROM paquete_hosting ORDER BY nombre",
                (rs, i) -> {
                    PaqueteHosting paquete = new PaqueteHosting();
                    paquete.setIdPaqueteHosting(rs.getObject("id_paquete_hosting", UUID.class));
                    paquete.setNombre(rs.getString("nombre"));
                    paquete.setDescripcion(rs.getString("descripcion"));
                    paquete.setPrecio(rs.getDouble("precio"));
                    return paquete;
                }));
    }
}
