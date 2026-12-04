package com.chibchaweb.gestiondecliente.mapeo;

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
 * Acceso a datos de las tarjetas de crédito mediante {@link JdbcTemplate}.
 *
 * <p>La tarjeta no tiene tabla propia: se guarda en las columnas {@code tarjeta_*} de la fila de su
 * cliente y se identifica por {@code tarjeta_id}. Al leerla se usa el constructor de tarjetas que reconoce
 * el número, para devolver la subclase de la franquicia correcta (Visa, MasterCard o Diners).</p>
 */
@Component
public class TarjetaCreditoMapper {

    private static final CreadorTarjeta[] CREADORES = {new CreadorTarjetaVisa(), new CreadorTarjetaMasterCard(), new CreadorTarjetaDiners()};

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public TarjetaCreditoMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param tarjeta tarjeta con identificador y datos nuevos
     * @return la misma tarjeta
     */
    public TarjetaCredito actualizarTarjeta(TarjetaCredito tarjeta) {
        jdbc.update("UPDATE cliente SET tarjeta_numero = ?, tarjeta_fecha_expiracion = ?, tarjeta_codigo_seguridad = ? WHERE tarjeta_id = ?",
                tarjeta.getNumeroTarjeta(), tarjeta.getFechaExpiracion(), tarjeta.getCodigoSeguridad(), tarjeta.getIdTarjetaCredito());
        return tarjeta;
    }

    /**
     * @param idTarjeta identificador de la tarjeta
     * @return la tarjeta de la franquicia que corresponda, o {@code null} si no existe
     */
    public TarjetaCredito buscarTarjetaPorID(UUID idTarjeta) {
        List<TarjetaCredito> encontradas = jdbc.query(
                "SELECT tarjeta_id, tarjeta_numero, tarjeta_fecha_expiracion, tarjeta_codigo_seguridad FROM cliente WHERE tarjeta_id = ?",
                (rs, i) -> leer(rs), idTarjeta);
        return encontradas.isEmpty() ? null : encontradas.get(0);
    }

    /**
     * Guarda los datos de una tarjeta nueva en la fila del cliente que tiene reservado su identificador.
     *
     * @param tarjeta tarjeta con el mismo identificador que se reservó al crear el cliente
     * @return la tarjeta, o {@code null} si ningún cliente tenía reservado ese identificador
     */
    public TarjetaCredito crearTarjeta(TarjetaCredito tarjeta) {
        int filas = jdbc.update("UPDATE cliente SET tarjeta_numero = ?, tarjeta_fecha_expiracion = ?, tarjeta_codigo_seguridad = ? WHERE tarjeta_id = ?",
                tarjeta.getNumeroTarjeta(), tarjeta.getFechaExpiracion(), tarjeta.getCodigoSeguridad(), tarjeta.getIdTarjetaCredito());
        return filas > 0 ? tarjeta : null;
    }

    /**
     * Reconstruye la tarjeta de la fila actual. Recorre los constructores de tarjetas (patrón Builder) y usa
     * el primero que reconoce el número para obtener la subclase correcta.
     *
     * @param rs resultado posicionado en la fila
     * @return la tarjeta, o {@code null} si el cliente aún no tiene tarjeta
     * @throws SQLException si falta alguna columna
     */
    public static TarjetaCredito leer(ResultSet rs) throws SQLException {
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
            // Número de una franquicia que ningún constructor reconoce: se cargan los datos tal como están.
            tarjeta = new TarjetaCredito();
            tarjeta.setNumeroTarjeta(numero);
            tarjeta.setFechaExpiracion(rs.getString("tarjeta_fecha_expiracion"));
            tarjeta.setCodigoSeguridad(rs.getString("tarjeta_codigo_seguridad"));
        }
        tarjeta.setIdTarjetaCredito(rs.getObject("tarjeta_id", UUID.class));
        return tarjeta;
    }
}
