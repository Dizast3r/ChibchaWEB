package com.chibchaweb.gestiondecliente.mapeo;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjeta;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaDiners;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaMasterCard;
import com.chibchaweb.gestiondecliente.dominio.CreadorTarjetaVisa;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de los clientes (tabla {@code cliente}) mediante {@link JdbcTemplate}.
 *
 * <p>Como la tarjeta de crédito es parte del cliente (composición), sus datos se guardan en columnas de
 * la misma fila ({@code tarjeta_*}). Este mapper los lee junto con el cliente; escribirlos es tarea de
 * {@link TarjetaCreditoMapper}.</p>
 */
@Component
public class ClienteMapper {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public ClienteMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Guarda los cambios de los datos personales y de contacto de un cliente.
     *
     * @param cliente cliente con identificador
     * @return el cliente si se actualizó, o {@code null} si no existía
     */
    public Cliente actualizarCliente(Cliente cliente) {
        int filas = jdbc.update("UPDATE cliente SET cedula = ?, nombres = ?, apellidos = ?, direccion = ?, telefono = ?, url_sitio_web = ? "
                        + "WHERE id_cliente = ?",
                cliente.getCedula(), cliente.getNombres(), cliente.getApellidos(), cliente.getDireccion(), cliente.getTelefono(),
                cliente.getUrlSitioWeb(), cliente.getIdCliente());
        return filas == 1 ? cliente : null;
    }

    /**
     * @param cedula cédula del cliente
     * @return el cliente con su usuario y su tarjeta, o {@code null} si no existe
     */
    public Cliente buscarClientePorCedula(String cedula) {
        for (Cliente cliente : buscarTodosLosClientes()) {
            if (cliente.getCedula().equals(cedula)) {
                return cliente;
            }
        }
        return null;
    }

    /**
     * Lee todos los clientes con el correo de su usuario y su tarjeta. Para la tarjeta actúa como director
     * del patrón Builder: usa el primer constructor de tarjetas que reconoce el número, así cada cliente
     * queda con la subclase de su franquicia.
     *
     * @return todos los clientes, ordenados por correo
     */
    public Vector<Cliente> buscarTodosLosClientes() {
        return new Vector<>(jdbc.query("SELECT c.id_cliente, c.cedula, c.nombres, c.apellidos, c.direccion, c.telefono, c.url_sitio_web, "
                + "c.tarjeta_id, c.tarjeta_numero, c.tarjeta_fecha_expiracion, c.tarjeta_codigo_seguridad, u.id_usuario, u.correo "
                + "FROM cliente c JOIN usuario u ON u.id_usuario = c.id_usuario ORDER BY u.correo", (rs, i) -> {
                    Cliente cliente = new Cliente();
                    cliente.setIdCliente(rs.getObject("id_cliente", UUID.class));
                    cliente.setCedula(rs.getString("cedula"));
                    cliente.setNombres(rs.getString("nombres"));
                    cliente.setApellidos(rs.getString("apellidos"));
                    cliente.setDireccion(rs.getString("direccion"));
                    cliente.setTelefono(rs.getString("telefono"));
                    cliente.setUrlSitioWeb(rs.getString("url_sitio_web"));
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getObject("id_usuario", UUID.class));
                    usuario.setCorreo(rs.getString("correo"));
                    cliente.setUsuario(usuario);
                    String numero = rs.getString("tarjeta_numero");
                    if (numero != null) {
                        TarjetaCredito tarjeta = null;
                        for (CreadorTarjeta creador : new CreadorTarjeta[] {new CreadorTarjetaVisa(), new CreadorTarjetaMasterCard(), new CreadorTarjetaDiners()}) {
                            if (creador.reconoce(numero)) {
                                tarjeta = creador.crearTarjeta(numero, rs.getString("tarjeta_fecha_expiracion"), rs.getString("tarjeta_codigo_seguridad"));
                                break;
                            }
                        }
                        if (tarjeta == null) {
                            // Ningún constructor reconoce el número: se cargan los datos tal como están guardados.
                            tarjeta = new TarjetaCredito();
                            tarjeta.setNumeroTarjeta(numero);
                            tarjeta.setFechaExpiracion(rs.getString("tarjeta_fecha_expiracion"));
                            tarjeta.setCodigoSeguridad(rs.getString("tarjeta_codigo_seguridad"));
                        }
                        tarjeta.setIdTarjetaCredito(rs.getObject("tarjeta_id", UUID.class));
                        cliente.setTarjeta(tarjeta);
                    }
                    return cliente;
                }));
    }

    /**
     * Inserta un cliente nuevo. Deja reservado el identificador de su tarjeta ({@code tarjeta_id}) para que
     * luego {@link TarjetaCreditoMapper#crearTarjeta} complete los datos de la tarjeta en la misma fila.
     *
     * @param cliente cliente con su usuario y, si la tiene, su tarjeta
     * @return el cliente guardado, ya con su identificador
     */
    public Cliente crearCliente(Cliente cliente) {
        if (cliente.getIdCliente() == null) {
            cliente.setIdCliente(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO cliente (id_cliente, id_usuario, cedula, nombres, apellidos, direccion, telefono, url_sitio_web, tarjeta_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                cliente.getIdCliente(), cliente.getUsuario().getIdUsuario(), cliente.getCedula(), cliente.getNombres(),
                cliente.getApellidos(), cliente.getDireccion(), cliente.getTelefono(), cliente.getUrlSitioWeb(),
                cliente.getTarjeta() == null ? null : cliente.getTarjeta().getIdTarjetaCredito());
        return cliente;
    }
}
