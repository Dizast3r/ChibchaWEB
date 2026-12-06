package com.chibchaweb.portalcliente.mapeo;

import com.chibchaweb.portalcliente.dominio.SolicitudCobroDominio;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que persiste las solicitudes de cobro de dominio (tabla solicitud_cobro_dominio). */
@Component
public class SolicitudCobroDominioMapper {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public SolicitudCobroDominioMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Registra una nueva solicitud de cobro de dominio y la devuelve. */
    public SolicitudCobroDominio crearSolicitudCobroDominio(SolicitudCobroDominio solicitudCobroDominio) {
        if (solicitudCobroDominio.getIdSolCobroDominio() == null) {
            solicitudCobroDominio.setIdSolCobroDominio(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO solicitud_cobro_dominio (id_solicitud_cobro, id_cliente, tipo, estado, plan_pago) "
                        + "VALUES (?, ?, ?, ?::estado_solicitud_cobro, ?::plan_pago)",
                solicitudCobroDominio.getIdSolCobroDominio(), solicitudCobroDominio.getCliente().getIdCliente(),
                solicitudCobroDominio.getTipo(), solicitudCobroDominio.getEstado(), solicitudCobroDominio.getPlanPago());
        return solicitudCobroDominio;
    }

    /** Modifica una solicitud de cobro de dominio existente y la devuelve. */
    public SolicitudCobroDominio modificarSolicitudCobroDominio(SolicitudCobroDominio solicitudCobroDominio) {
        jdbc.update("UPDATE solicitud_cobro_dominio SET tipo = ?, estado = ?::estado_solicitud_cobro, plan_pago = ?::plan_pago WHERE id_solicitud_cobro = ?",
                solicitudCobroDominio.getTipo(), solicitudCobroDominio.getEstado(), solicitudCobroDominio.getPlanPago(),
                solicitudCobroDominio.getIdSolCobroDominio());
        return solicitudCobroDominio;
    }
}
