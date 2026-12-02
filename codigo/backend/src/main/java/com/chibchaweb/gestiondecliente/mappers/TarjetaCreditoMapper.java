package com.chibchaweb.gestiondecliente.mappers;

import com.chibchaweb.gestiondecliente.dominio.CreadorTarjeta;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaDiners;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaMasterCard;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaVisa;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Clase de acceso a datos que gestiona la persistencia de las tarjetas de crédito de los clientes: las crea,
 * las busca por su identificador y las actualiza. Por el mapeo dependiente (sección 8.4), la tarjeta se guarda
 * en las columnas tarjeta_* de la fila de su cliente, identificada por tarjeta_id.
 */
@Component
public class TarjetaCreditoMapper {

    private static final CreadorTarjeta[] CREADORES = {new CreadorTarjetaVisa(), new CreadorTarjetaMasterCard(), new CreadorTarjetaDiners()};

    private final JdbcTemplate jdbc;

    public TarjetaCreditoMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Actualiza los datos de una tarjeta de crédito registrada. */
    public TarjetaCredito actualizarTarjeta(TarjetaCredito tarjeta) {
        jdbc.update("UPDATE cliente SET tarjeta_numero = ?, tarjeta_fecha_expiracion = ?, tarjeta_codigo_seguridad = ? WHERE tarjeta_id = ?",
                tarjeta.getNumeroTarjeta(), tarjeta.getFechaExpiracion(), tarjeta.getCodigoSeguridad(), tarjeta.getIdTarjetaCredito());
        return tarjeta;
    }

    /** Busca una tarjeta de crédito por su identificador; devuelve null si no existe. */
    public TarjetaCredito buscarTarjetaPorID(UUID idTarjeta) {
        List<TarjetaCredito> encontradas = jdbc.query(
                "SELECT tarjeta_id, tarjeta_numero, tarjeta_fecha_expiracion, tarjeta_codigo_seguridad FROM cliente WHERE tarjeta_id = ?",
                (rs, i) -> leer(rs), idTarjeta);
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    /** Registra una tarjeta de crédito nueva en la fila del cliente que tiene reservado su identificador. */
    public TarjetaCredito crearTarjeta(TarjetaCredito tarjeta) {
        int filas = jdbc.update("UPDATE cliente SET tarjeta_numero = ?, tarjeta_fecha_expiracion = ?, tarjeta_codigo_seguridad = ? WHERE tarjeta_id = ?",
                tarjeta.getNumeroTarjeta(), tarjeta.getFechaExpiracion(), tarjeta.getCodigoSeguridad(), tarjeta.getIdTarjetaCredito());
        return filas > 0 ? tarjeta : null;
    }

    /** Reconstruye la tarjeta con la franquicia correcta usando los creadores (Factory Method). */
    static TarjetaCredito leer(ResultSet rs) throws SQLException {
        String numero = rs.getString("tarjeta_numero");
        if (numero == null) {
            return null;
        }
        TarjetaCredito tarjeta = null;
        for (CreadorTarjeta creador : CREADORES) {
            if (creador.reconoce(numero)) {
                tarjeta = creador.crearTarjeta(numero, rs.getString("tarjeta_fecha_expiracion"), rs.getString("tarjeta_codigo_seguridad"));
                break;
            }
        }
        if (tarjeta == null) {
            // número de una franquicia no reconocida: se cargan los datos tal como están guardados
            tarjeta = new TarjetaCredito();
            tarjeta.setNumeroTarjeta(numero);
            tarjeta.setFechaExpiracion(rs.getString("tarjeta_fecha_expiracion"));
            tarjeta.setCodigoSeguridad(rs.getString("tarjeta_codigo_seguridad"));
        }
        tarjeta.setIdTarjetaCredito(rs.getObject("tarjeta_id", UUID.class));
        return tarjeta;
    }
}
