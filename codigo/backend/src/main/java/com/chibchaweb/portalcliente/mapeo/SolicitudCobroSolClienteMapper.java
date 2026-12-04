package com.chibchaweb.portalcliente.mapeo;

import com.chibchaweb.portalcliente.dominio.SolicitudCobroSolCliente;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que persiste las solicitudes de cobro derivadas de una solicitud de cliente (tabla solicitud_cobro_sol_cliente). */
@Component
public class SolicitudCobroSolClienteMapper {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public SolicitudCobroSolClienteMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Registra una nueva solicitud de cobro y la devuelve. */
    public SolicitudCobroSolCliente crearSolicitudCobroSolCliente(SolicitudCobroSolCliente solicitudCobroSolCliente) {
        if (solicitudCobroSolCliente.getIdSolCobroCliente() == null) {
            solicitudCobroSolCliente.setIdSolCobroCliente(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO solicitud_cobro_sol_cliente (id_solicitud_cobro, id_solicitud_cliente, tipo, estado, plan_pago) "
                        + "VALUES (?, ?, ?, ?::estado_solicitud_cobro, ?::plan_pago)",
                solicitudCobroSolCliente.getIdSolCobroCliente(), solicitudCobroSolCliente.getSolicitudCliente().getIdSolicitudCliente(),
                solicitudCobroSolCliente.getTipo(), solicitudCobroSolCliente.getEstado(), solicitudCobroSolCliente.getPlanPago());
        return solicitudCobroSolCliente;
    }

    /** Modifica la solicitud de cobro y la devuelve. */
    public SolicitudCobroSolCliente modificarSolicitudCobroSolCliente(SolicitudCobroSolCliente solicitudCobroSolCliente) {
        jdbc.update("UPDATE solicitud_cobro_sol_cliente SET tipo = ?, estado = ?::estado_solicitud_cobro, plan_pago = ?::plan_pago WHERE id_solicitud_cobro = ?",
                solicitudCobroSolCliente.getTipo(), solicitudCobroSolCliente.getEstado(), solicitudCobroSolCliente.getPlanPago(),
                solicitudCobroSolCliente.getIdSolCobroCliente());
        return solicitudCobroSolCliente;
    }
}
