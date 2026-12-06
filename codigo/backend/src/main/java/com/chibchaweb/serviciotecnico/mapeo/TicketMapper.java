package com.chibchaweb.serviciotecnico.mapeo;

import com.chibchaweb.serviciotecnico.dominio.Ticket;
import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import java.sql.Timestamp;
import java.util.Date;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de los tickets (tabla {@code ticket}) mediante {@link JdbcTemplate}. Al leer un ticket
 * también carga los datos básicos de su cliente solicitante.
 */
@Component
public class TicketMapper {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public TicketMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Guarda los cambios de un ticket (por ejemplo, al escalarlo o completarlo).
     *
     * @param ticket ticket con identificador
     * @return el mismo ticket
     */
    public Ticket actualizarTicket(Ticket ticket) {
        jdbc.update("UPDATE ticket SET titulo = ?, descripcion = ?, observaciones = ?, estado = ?::estado_ticket, prioridad = ?::nivel_prioridad "
                        + "WHERE id_ticket = ?",
                ticket.getTitulo(), ticket.getDescripcion(), ticket.getObservaciones(), ticket.getEstado(), ticket.getPrioridad(), ticket.getIdTicket());
        return ticket;
    }

    /**
     * @param idTicket identificador del ticket
     * @return el ticket, o {@code null} si no existe
     */
    public Ticket buscarTicket(UUID idTicket) {
        for (Ticket ticket : listarTickets()) {
            if (ticket.getIdTicket().equals(idTicket)) {
                return ticket;
            }
        }
        return null;
    }

    /**
     * Inserta un ticket nuevo; si no trae identificador se le asigna uno.
     *
     * @param ticket ticket con solicitante, título, descripción, fecha, estado y prioridad
     * @return el ticket guardado
     */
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

    /**
     * @param prioridad nivel de prioridad: BAJA, MEDIO o ALTA
     * @return los tickets de esa prioridad, del más reciente al más antiguo
     */
    public Vector<Ticket> filtrarPorPrioridad(String prioridad) {
        Vector<Ticket> tickets = new Vector<>();
        for (Ticket ticket : listarTickets()) {
            if (ticket.getPrioridad().equals(prioridad)) {
                tickets.add(ticket);
            }
        }
        return tickets;
    }

    /**
     * @param idCliente identificador del cliente solicitante
     * @return los tickets que ha reportado ese cliente, del más reciente al más antiguo
     */
    public Vector<Ticket> buscarTicketsCliente(UUID idCliente) {
        Vector<Ticket> tickets = new Vector<>();
        for (Ticket ticket : listarTickets()) {
            if (ticket.getSolicitante().getIdCliente().equals(idCliente)) {
                tickets.add(ticket);
            }
        }
        return tickets;
    }

    /**
     * Lee todos los tickets con los datos básicos de su cliente solicitante (identificador, cédula, teléfono
     * y correo de su cuenta).
     *
     * @return todos los tickets, del más reciente al más antiguo
     */
    public Vector<Ticket> listarTickets() {
        return new Vector<>(jdbc.query("SELECT t.id_ticket, t.titulo, t.descripcion, t.observaciones, t.fecha_creacion, "
                + "t.estado::text AS estado, t.prioridad::text AS prioridad, c.id_cliente, c.cedula, c.telefono, u.id_usuario, u.correo "
                + "FROM ticket t JOIN cliente c ON c.id_cliente = t.id_solicitante JOIN usuario u ON u.id_usuario = c.id_usuario "
                + "ORDER BY t.fecha_creacion DESC", (rs, i) -> {
                    Ticket ticket = new Ticket();
                    ticket.setIdTicket(rs.getObject("id_ticket", UUID.class));
                    ticket.setTitulo(rs.getString("titulo"));
                    ticket.setDescripcion(rs.getString("descripcion"));
                    ticket.setObservaciones(rs.getString("observaciones"));
                    Timestamp fecha = rs.getTimestamp("fecha_creacion");
                    ticket.setFechaCreacion(fecha == null ? null : new Date(fecha.getTime()));
                    ticket.setEstado(rs.getString("estado"));
                    ticket.setPrioridad(rs.getString("prioridad"));
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getObject("id_usuario", UUID.class));
                    usuario.setCorreo(rs.getString("correo"));
                    Cliente solicitante = new Cliente();
                    solicitante.setIdCliente(rs.getObject("id_cliente", UUID.class));
                    solicitante.setCedula(rs.getString("cedula"));
                    solicitante.setTelefono(rs.getString("telefono"));
                    solicitante.setUsuario(usuario);
                    ticket.setSolicitante(solicitante);
                    return ticket;
                }));
    }
}
