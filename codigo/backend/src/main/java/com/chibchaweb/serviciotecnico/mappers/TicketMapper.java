package com.chibchaweb.serviciotecnico.mappers;

import com.chibchaweb.serviciotecnico.dominio.NivelDePrioridad;
import com.chibchaweb.serviciotecnico.dominio.Ticket;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Clase de acceso a datos que realiza las operaciones CRUD y el filtrado de tickets (tabla ticket). */
@Component
public class TicketMapper {

    private static final String CONSULTA = "SELECT t.id_ticket, t.titulo, t.descripcion, t.observaciones, t.fecha_creacion, "
            + "t.estado::text AS estado, t.prioridad::text AS prioridad, c.id_cliente, c.cedula, c.telefono, u.id_usuario, u.correo "
            + "FROM ticket t JOIN cliente c ON c.id_cliente = t.id_solicitante JOIN usuario u ON u.id_usuario = c.id_usuario ";

    private final JdbcTemplate jdbc;

    public TicketMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Actualiza el ticket (escalar o marcar como completado) y lo devuelve. */
    public Ticket actualizarTicket(Ticket ticket) {
        jdbc.update("UPDATE ticket SET titulo = ?, descripcion = ?, observaciones = ?, estado = ?::estado_ticket, prioridad = ?::nivel_prioridad "
                        + "WHERE id_ticket = ?",
                ticket.getTitulo(), ticket.getDescripcion(), ticket.getObservaciones(), ticket.getEstado(), ticket.getPrioridad(), ticket.getIdTicket());
        return ticket;
    }

    /** Busca un ticket por su identificador; devuelve null si no existe. */
    public Ticket buscarTicket(UUID idTicket) {
        List<Ticket> encontrados = jdbc.query(CONSULTA + "WHERE t.id_ticket = ?", (rs, i) -> leer(rs), idTicket);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** Registra un ticket nuevo al enviar un reporte y lo devuelve. */
    public Ticket crearTicket(Ticket ticket) {
        if (ticket.getIdTicket() == null) {
            ticket.setIdTicket(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO ticket (id_ticket, id_solicitante, titulo, descripcion, observaciones, fecha_creacion, estado, prioridad) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?::estado_ticket, ?::nivel_prioridad)",
                ticket.getIdTicket(), ticket.getSolicitante().getIdCliente(), ticket.getTitulo(), ticket.getDescripcion(),
                ticket.getObservaciones(), new Timestamp(ticket.getFechaCreacion().getTime()), ticket.getEstado(), ticket.getPrioridad());
        return ticket;
    }

    /** Devuelve los tickets de la prioridad indicada. */
    public Vector<Ticket> filtrarPorPrioridad(NivelDePrioridad prioridad) {
        return new Vector<>(jdbc.query(CONSULTA + "WHERE t.prioridad = ?::nivel_prioridad ORDER BY t.fecha_creacion DESC",
                (rs, i) -> leer(rs), prioridad.name()));
    }

    /** Devuelve todos los tickets reportados. */
    public Vector<Ticket> listarTickets() {
        return new Vector<>(jdbc.query(CONSULTA + "ORDER BY t.fecha_creacion DESC", (rs, i) -> leer(rs)));
    }

    private static Ticket leer(ResultSet rs) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setIdTicket(rs.getObject("id_ticket", UUID.class));
        ticket.setTitulo(rs.getString("titulo"));
        ticket.setDescripcion(rs.getString("descripcion"));
        ticket.setObservaciones(rs.getString("observaciones"));
        Timestamp fecha = rs.getTimestamp("fecha_creacion");
        ticket.setFechaCreacion(fecha == null ? null : new java.util.Date(fecha.getTime()));
        ticket.setEstado(rs.getString("estado"));
        ticket.setPrioridad(rs.getString("prioridad"));
        Cliente solicitante = new Cliente();
        solicitante.setIdCliente(rs.getObject("id_cliente", UUID.class));
        solicitante.setCedula(rs.getString("cedula"));
        solicitante.setTelefono(rs.getString("telefono"));
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(rs.getObject("id_usuario", UUID.class));
        usuario.setCorreo(rs.getString("correo"));
        solicitante.setUsuario(usuario);
        ticket.setSolicitante(solicitante);
        return ticket;
    }
}
