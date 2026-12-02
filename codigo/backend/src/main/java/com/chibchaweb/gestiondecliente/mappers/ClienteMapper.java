package com.chibchaweb.gestiondecliente.mappers;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Clase de acceso a datos que gestiona la persistencia de los clientes (tabla cliente).
 * Por la composición Cliente – TarjetaCredito (mapeo dependiente), los datos de la tarjeta son columnas de
 * la tabla cliente: este mapper los lee junto con el cliente y TarjetaCreditoMapper los escribe.
 */
@Component
public class ClienteMapper {

    static final String CONSULTA = "SELECT c.id_cliente, c.cedula, c.direccion, c.telefono, c.url_sitio_web, "
            + "c.tarjeta_id, c.tarjeta_numero, c.tarjeta_fecha_expiracion, c.tarjeta_codigo_seguridad, u.id_usuario, u.correo "
            + "FROM cliente c JOIN usuario u ON u.id_usuario = c.id_usuario ";

    private final JdbcTemplate jdbc;

    public ClienteMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Actualiza los datos de un cliente y lo devuelve. */
    public Cliente actualizarCliente(Cliente cliente) {
        jdbc.update("UPDATE cliente SET cedula = ?, direccion = ?, telefono = ?, url_sitio_web = ? WHERE id_cliente = ?",
                cliente.getCedula(), cliente.getDireccion(), cliente.getTelefono(), cliente.getUrlSitioWeb(), cliente.getIdCliente());
        return cliente;
    }

    /** Busca el cliente con esa cédula; devuelve null si no existe. */
    public Cliente buscarClientePorCedula(String cedula) {
        List<Cliente> encontrados = jdbc.query(CONSULTA + "WHERE c.cedula = ?", (rs, i) -> leer(rs), cedula);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** Devuelve todos los clientes registrados. */
    public Vector<Cliente> buscarTodosLosClientes() {
        return new Vector<>(jdbc.query(CONSULTA + "ORDER BY u.correo", (rs, i) -> leer(rs)));
    }

    /** Registra un nuevo cliente y lo devuelve. Deja reservado el identificador de su tarjeta (tarjeta_id). */
    public Cliente crearCliente(Cliente cliente) {
        if (cliente.getIdCliente() == null) {
            cliente.setIdCliente(UUID.randomUUID());
        }
        UUID idTarjeta = cliente.getTarjeta() == null ? null : cliente.getTarjeta().getIdTarjetaCredito();
        jdbc.update("INSERT INTO cliente (id_cliente, id_usuario, cedula, direccion, telefono, url_sitio_web, tarjeta_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
                cliente.getIdCliente(), cliente.getUsuario().getIdUsuario(), cliente.getCedula(), cliente.getDireccion(),
                cliente.getTelefono(), cliente.getUrlSitioWeb(), idTarjeta);
        return cliente;
    }

    /** Construye el Cliente (con su usuario y su tarjeta) a partir de una fila de la consulta. */
    static Cliente leer(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(rs.getObject("id_cliente", UUID.class));
        cliente.setCedula(rs.getString("cedula"));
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
