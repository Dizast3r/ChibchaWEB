package com.chibchaweb.gestionempleado.mapeo;

import com.chibchaweb.gestionempleado.dominio.Empleado;

import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.Vector;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Acceso a datos de los empleados (tabla {@code empleado}) mediante {@link JdbcTemplate}. La fecha de ingreso
 * se guarda como DATE en PostgreSQL y en el dominio se maneja como texto dd/MM/aaaa.
 */
@Component
public class EmpleadoMapper {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String CONSULTA = "SELECT e.id_empleado, e.edad, e.fecha_de_ingreso, e.puesto, e.salario, u.id_usuario, u.correo "
            + "FROM empleado e LEFT JOIN usuario u ON u.id_usuario = e.id_usuario ";

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    /** @param jdbc plantilla JDBC configurada por Spring Boot */
    public EmpleadoMapper(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param idEmpleado identificador del empleado
     * @return el empleado, o {@code null} si no existe
     */
    public Empleado buscarEmpleadoPorID(UUID idEmpleado) {
        List<Empleado> encontrados = jdbc.query(CONSULTA + "WHERE e.id_empleado = ?", (rs, i) -> leer(rs), idEmpleado);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    /** @return todos los empleados, del ingreso más reciente al más antiguo */
    public Vector<Empleado> buscarTodosLosEmpleados() {
        return new Vector<>(jdbc.query(CONSULTA + "ORDER BY e.fecha_de_ingreso DESC, e.puesto", (rs, i) -> leer(rs)));
    }

    /**
     * Inserta un empleado; si no trae identificador se le asigna uno.
     *
     * @param empleado empleado a guardar
     * @return el empleado guardado
     */
    public Empleado crearEmpleado(Empleado empleado) {
        if (empleado.getIdEmpleado() == null) {
            empleado.setIdEmpleado(UUID.randomUUID());
        }
        jdbc.update("INSERT INTO empleado (id_empleado, id_usuario, edad, fecha_de_ingreso, puesto, salario) VALUES (?, ?, ?, ?, ?, ?)",
                empleado.getIdEmpleado(), empleado.getUsuario() == null ? null : empleado.getUsuario().getIdUsuario(),
                empleado.getEdad(), Date.valueOf(LocalDate.parse(empleado.getFechaDeIngreso(), FORMATO)),
                empleado.getPuesto(), empleado.getSalario());
        return empleado;
    }

    /** Construye un {@link Empleado} a partir de la fila actual del resultado. */
    private static Empleado leer(ResultSet rs) throws SQLException {
        Empleado empleado = new Empleado();
        empleado.setIdEmpleado(rs.getObject("id_empleado", UUID.class));
        empleado.setEdad(rs.getInt("edad"));
        Date ingreso = rs.getDate("fecha_de_ingreso");
        empleado.setFechaDeIngreso(ingreso == null ? null : ingreso.toLocalDate().format(FORMATO));
        empleado.setPuesto(rs.getString("puesto"));
        empleado.setSalario(rs.getDouble("salario"));
        UUID idUsuario = rs.getObject("id_usuario", UUID.class);
        if (idUsuario != null) {
            Usuario usuario = new Usuario();
            usuario.setIdUsuario(idUsuario);
            usuario.setCorreo(rs.getString("correo"));
            empleado.setUsuario(usuario);
        }
        return empleado;
    }
}
