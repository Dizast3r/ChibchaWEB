package com.chibchaweb.portalcliente.mapeo;

import com.chibchaweb.gestiondecliente.mapeo.ClienteMapper;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de las solicitudes de hosting de los clientes (tabla {@code solicitud_cliente}) mediante
 * {@link JdbcTemplate}. Al leer una solicitud también carga su paquete y su cliente.
 */
@Component
public class SolicitudClienteMapper {

    private static final String CONSULTA = "SELECT s.id_solicitud_cliente, s.plan_de_pago::text AS plan_de_pago, s.estado::text AS estado, "
            + "p.id_paquete_hosting, p.nombre, p.descripcion, p.precio, "
            + "c.id_cliente, c.cedula, c.nombres, c.apellidos, c.direccion, c.telefono, c.url_sitio_web, c.tarjeta_id, c.tarjeta_numero, "
            + "c.tarjeta_fecha_expiracion, c.tarjeta_codigo_seguridad, u.id_usuario, u.correo "
            + "FROM solicitud_cliente s JOIN paquete_hosting p ON p.id_paquete_hosting = s.id_paquete_hosting "
            + "JOIN cliente c ON c.id_cliente = s.id_cliente JOIN usuario u ON u.id_usuario = c.id_usuario ";

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public SolicitudClienteMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Guarda el plan de pago y el estado de una solicitud.
     *
     * @param solicitud solicitud con identificador
     * @return la misma solicitud
     */
    public SolicitudCliente actualizarSolicitudCliente(SolicitudCliente solicitud) {
        jdbc.update("UPDATE solicitud_cliente SET plan_de_pago = ?::plan_de_pago, estado = ?::estado_solicitud_cliente WHERE id_solicitud_cliente = ?",
                solicitud.getPlanDePago(), solicitud.getEstado(), solicitud.getIdSolicitudCliente());
        return solicitud;
    }

    /**
     * @param idSolicitudCliente identificador de la solicitud
     * @return la solicitud con su paquete y su cliente, o {@code null} si no existe
     */
    public SolicitudCliente buscarSolicitudCliente(UUID idSolicitudCliente) {
        List<SolicitudCliente> encontradas = jdbc.query(CONSULTA + "WHERE s.id_solicitud_cliente = ?", (rs, i) -> leer(rs), idSolicitudCliente);
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    /**
     * @param idCliente identificador del cliente
     * @return todas las solicitudes de ese cliente; vacía si no tiene
     */
    public Vector<SolicitudCliente> buscarSolicitudesPorCliente(UUID idCliente) {
        return new Vector<>(jdbc.query(CONSULTA + "WHERE s.id_cliente = ? ORDER BY p.nombre", (rs, i) -> leer(rs), idCliente));
    }

    /**
     * Inserta una solicitud nueva; si no trae identificador se le asigna uno.
     *
     * @param solicitud solicitud con cliente, paquete, plan de pago y estado
     * @return la solicitud guardada
     */
    public SolicitudCliente crearSolicitudCliente(SolicitudCliente solicitud) {
        if (solicitud.getIdSolicitudCliente() == null) {
            solicitud.setIdSolicitudCliente(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO solicitud_cliente (id_solicitud_cliente, id_cliente, id_paquete_hosting, plan_de_pago, estado) "
                        + "VALUES (?, ?, ?, ?::plan_de_pago, ?::estado_solicitud_cliente)",
                solicitud.getIdSolicitudCliente(), solicitud.getCliente().getIdCliente(), solicitud.getPaqueteHosting().getIdPaqueteHosting(),
                solicitud.getPlanDePago(), solicitud.getEstado());
        return solicitud;
    }

    /** Construye una {@link SolicitudCliente} a partir de la fila actual de {@link #CONSULTA}. */
    private static SolicitudCliente leer(ResultSet rs) throws SQLException {
        SolicitudCliente solicitud = new SolicitudCliente();
        solicitud.setIdSolicitudCliente(rs.getObject("id_solicitud_cliente", UUID.class));
        solicitud.setPlanDePago(rs.getString("plan_de_pago"));
        solicitud.setEstado(rs.getString("estado"));
        solicitud.setPaqueteHosting(PaqueteHostingMapper.leer(rs));
        solicitud.setCliente(ClienteMapper.leer(rs));
        return solicitud;
    }
}
