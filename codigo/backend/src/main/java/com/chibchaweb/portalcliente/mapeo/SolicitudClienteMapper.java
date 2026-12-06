package com.chibchaweb.portalcliente.mapeo;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.portalcliente.dominio.PaqueteHosting;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de las solicitudes de hosting de los clientes (tabla {@code solicitud_cliente}) mediante
 * {@link JdbcTemplate}. Al leer una solicitud carga también su paquete; del cliente solo carga el
 * identificador, porque las solicitudes siempre se consultan para un cliente ya conocido.
 */
@Component
public class SolicitudClienteMapper {

    private final JdbcTemplate jdbc;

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
     * @return la solicitud con su paquete, o {@code null} si no existe
     */
    public SolicitudCliente buscarSolicitudCliente(UUID idSolicitudCliente) {
        List<SolicitudCliente> encontradas = jdbc.query("SELECT s.id_solicitud_cliente, s.id_cliente, s.plan_de_pago::text AS plan_de_pago, "
                + "s.estado::text AS estado, p.id_paquete_hosting, p.nombre, p.descripcion, p.precio FROM solicitud_cliente s "
                + "JOIN paquete_hosting p ON p.id_paquete_hosting = s.id_paquete_hosting WHERE s.id_solicitud_cliente = ?", (rs, i) -> {
                    PaqueteHosting paquete = new PaqueteHosting();
                    paquete.setIdPaqueteHosting(rs.getObject("id_paquete_hosting", UUID.class));
                    paquete.setNombre(rs.getString("nombre"));
                    paquete.setDescripcion(rs.getString("descripcion"));
                    paquete.setPrecio(rs.getDouble("precio"));
                    Cliente cliente = new Cliente();
                    cliente.setIdCliente(rs.getObject("id_cliente", UUID.class));
                    SolicitudCliente solicitud = new SolicitudCliente();
                    solicitud.setIdSolicitudCliente(rs.getObject("id_solicitud_cliente", UUID.class));
                    solicitud.setPlanDePago(rs.getString("plan_de_pago"));
                    solicitud.setEstado(rs.getString("estado"));
                    solicitud.setPaqueteHosting(paquete);
                    solicitud.setCliente(cliente);
                    return solicitud;
                }, idSolicitudCliente);
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    /**
     * Lee las solicitudes de un cliente.
     *
     * @param idCliente identificador del cliente
     * @return todas las solicitudes de ese cliente, ordenadas por paquete; vacía si no tiene
     */
    public Vector<SolicitudCliente> buscarSolicitudPorCliente(UUID idCliente) {
        return new Vector<>(jdbc.query("SELECT s.id_solicitud_cliente, s.id_cliente, s.plan_de_pago::text AS plan_de_pago, "
                + "s.estado::text AS estado, p.id_paquete_hosting, p.nombre, p.descripcion, p.precio FROM solicitud_cliente s "
                + "JOIN paquete_hosting p ON p.id_paquete_hosting = s.id_paquete_hosting WHERE s.id_cliente = ? ORDER BY p.nombre", (rs, i) -> {
                    PaqueteHosting paquete = new PaqueteHosting();
                    paquete.setIdPaqueteHosting(rs.getObject("id_paquete_hosting", UUID.class));
                    paquete.setNombre(rs.getString("nombre"));
                    paquete.setDescripcion(rs.getString("descripcion"));
                    paquete.setPrecio(rs.getDouble("precio"));
                    Cliente cliente = new Cliente();
                    cliente.setIdCliente(rs.getObject("id_cliente", UUID.class));
                    SolicitudCliente solicitud = new SolicitudCliente();
                    solicitud.setIdSolicitudCliente(rs.getObject("id_solicitud_cliente", UUID.class));
                    solicitud.setPlanDePago(rs.getString("plan_de_pago"));
                    solicitud.setEstado(rs.getString("estado"));
                    solicitud.setPaqueteHosting(paquete);
                    solicitud.setCliente(cliente);
                    return solicitud;
                }, idCliente));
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
}
