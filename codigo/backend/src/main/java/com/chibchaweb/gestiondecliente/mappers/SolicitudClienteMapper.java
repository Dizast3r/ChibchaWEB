package com.chibchaweb.gestiondecliente.mappers;

import com.chibchaweb.gestiondecliente.dominio.SolicitudCliente;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que gestiona la persistencia de las solicitudes de cliente (tabla solicitud_cliente). */
@Component
public class SolicitudClienteMapper {

    private final JdbcTemplate jdbc;

    public SolicitudClienteMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Actualiza la solicitud (plan de pago y estado) y la devuelve. */
    public SolicitudCliente actualizarSolicitudCliente(SolicitudCliente solicitud) {
        jdbc.update("UPDATE solicitud_cliente SET plan_de_pago = ?::plan_de_pago, estado = ?::estado_solicitud_cliente WHERE id_solicitud_cliente = ?",
                solicitud.getPlanDePago(), solicitud.getEstado(), solicitud.getIdSolicitudCliente());
        return solicitud;
    }

    /** Busca una solicitud por su identificador; devuelve null si no existe. */
    public SolicitudCliente buscarSolicitudCliente(UUID idSolicitudCliente) {
        List<SolicitudCliente> encontradas = jdbc.query(
                "SELECT s.id_solicitud_cliente, s.plan_de_pago::text AS plan_de_pago, s.estado::text AS estado, "
                        + "p.id_paquete_hosting, p.nombre, p.descripcion, p.precio, "
                        + "c.id_cliente, c.cedula, c.direccion, c.telefono, c.url_sitio_web, c.tarjeta_id, c.tarjeta_numero, "
                        + "c.tarjeta_fecha_expiracion, c.tarjeta_codigo_seguridad, u.id_usuario, u.correo "
                        + "FROM solicitud_cliente s JOIN paquete_hosting p ON p.id_paquete_hosting = s.id_paquete_hosting "
                        + "JOIN cliente c ON c.id_cliente = s.id_cliente JOIN usuario u ON u.id_usuario = c.id_usuario "
                        + "WHERE s.id_solicitud_cliente = ?",
                (rs, i) -> {
                    SolicitudCliente s = new SolicitudCliente();
                    s.setIdSolicitudCliente(rs.getObject("id_solicitud_cliente", UUID.class));
                    s.setPlanDePago(rs.getString("plan_de_pago"));
                    s.setEstado(rs.getString("estado"));
                    s.setPaqueteHosting(PaqueteHostingMapper.leer(rs));
                    s.setCliente(ClienteMapper.leer(rs));
                    return s;
                }, idSolicitudCliente);
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    /** Registra una nueva solicitud y la devuelve. */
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
