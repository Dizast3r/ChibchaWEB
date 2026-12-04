package com.chibchaweb.gestiondecliente.mapeo;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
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

    /** Consulta base con las columnas que necesita {@link #leer(ResultSet)}. */
    public static final String CONSULTA = "SELECT c.id_cliente, c.cedula, c.nombres, c.apellidos, c.direccion, c.telefono, c.url_sitio_web, "
            + "c.tarjeta_id, c.tarjeta_numero, c.tarjeta_fecha_expiracion, c.tarjeta_codigo_seguridad, u.id_usuario, u.correo "
            + "FROM cliente c JOIN usuario u ON u.id_usuario = c.id_usuario ";

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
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
        List<Cliente> encontrados = jdbc.query(CONSULTA + "WHERE c.cedula = ?", (rs, i) -> leer(rs), cedula);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** @return todos los clientes, ordenados por correo */
    public Vector<Cliente> buscarTodosLosClientes() {
        return new Vector<>(jdbc.query(CONSULTA + "ORDER BY u.correo", (rs, i) -> leer(rs)));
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
        UUID idTarjeta = cliente.getTarjeta() == null ? null : cliente.getTarjeta().getIdTarjetaCredito();
        jdbc.update("INSERT INTO cliente (id_cliente, id_usuario, cedula, nombres, apellidos, direccion, telefono, url_sitio_web, tarjeta_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                cliente.getIdCliente(), cliente.getUsuario().getIdUsuario(), cliente.getCedula(), cliente.getNombres(),
                cliente.getApellidos(), cliente.getDireccion(), cliente.getTelefono(), cliente.getUrlSitioWeb(), idTarjeta);
        return cliente;
    }

    /**
     * Construye un {@link Cliente}, con su usuario y su tarjeta, a partir de la fila actual. Lo reutilizan
     * otros mappers que consultan tablas relacionadas con el cliente y seleccionan las mismas columnas.
     *
     * @param rs resultado posicionado en la fila que se va a leer
     * @return el cliente construido
     * @throws SQLException si falta alguna columna
     */
    public static Cliente leer(ResultSet rs) throws SQLException {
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
        cliente.setTarjeta(TarjetaCreditoMapper.leer(rs));
        return cliente;
    }
}
