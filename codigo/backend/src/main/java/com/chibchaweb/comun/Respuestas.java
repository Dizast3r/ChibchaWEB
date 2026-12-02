package com.chibchaweb.comun;

import com.chibchaweb.autorizaciondeusuario.dominio.Permiso;
import com.chibchaweb.autorizaciondeusuario.dominio.Usuario;
import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.SolicitudCliente;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;
import com.chibchaweb.gestionempleado.dominio.Empleado;
import com.chibchaweb.serviciotecnico.dominio.Ticket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de presentación: convierte los objetos del dominio en la información que se envía a la interfaz.
 * Nunca envía el hash de la contraseña ni el código de seguridad de la tarjeta, y el número de la tarjeta
 * se envía enmascarado.
 */
public final class Respuestas {

    private Respuestas() {
    }

    public static Map<String, Object> usuario(Usuario usuario) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("idUsuario", usuario.getIdUsuario());
        r.put("correo", usuario.getCorreo());
        if (usuario.getRol() != null) {
            Map<String, Object> rol = new LinkedHashMap<>();
            rol.put("idRol", usuario.getRol().getIdRol());
            rol.put("nombre", usuario.getRol().getNombre());
            List<String> modulos = new ArrayList<>();
            for (Permiso permiso : usuario.getRol().getPermisos()) {
                modulos.add(permiso.getModuloAccesible());
            }
            rol.put("permisos", modulos);
            r.put("rol", rol);
        }
        return r;
    }

    public static Map<String, Object> tarjeta(TarjetaCredito tarjeta) {
        if (tarjeta == null) {
            return null;
        }
        String numero = tarjeta.getNumeroTarjeta();
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("idTarjetaCredito", tarjeta.getIdTarjetaCredito());
        r.put("franquicia", tarjeta.getClass().getSimpleName().replace("Tarjeta", ""));
        r.put("numeroTarjeta", numero == null || numero.length() < 4 ? "****" : "**** " + numero.substring(numero.length() - 4));
        r.put("fechaExpiracion", tarjeta.getFechaExpiracion());
        return r;
    }

    public static Map<String, Object> cliente(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("idCliente", cliente.getIdCliente());
        r.put("cedula", cliente.getCedula());
        r.put("direccion", cliente.getDireccion());
        r.put("telefono", cliente.getTelefono());
        r.put("urlSitioWeb", cliente.getUrlSitioWeb());
        r.put("correo", cliente.getUsuario() == null ? null : cliente.getUsuario().getCorreo());
        r.put("idUsuario", cliente.getUsuario() == null ? null : cliente.getUsuario().getIdUsuario());
        r.put("tarjeta", tarjeta(cliente.getTarjeta()));
        return r;
    }

    public static Map<String, Object> solicitud(SolicitudCliente solicitud) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("idSolicitudCliente", solicitud.getIdSolicitudCliente());
        r.put("paqueteHosting", solicitud.getPaqueteHosting() == null ? null : solicitud.getPaqueteHosting().getNombre());
        r.put("planDePago", solicitud.getPlanDePago());
        r.put("estado", solicitud.getEstado());
        return r;
    }

    public static Map<String, Object> empleado(Empleado empleado) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("idEmpleado", empleado.getIdEmpleado());
        r.put("edad", empleado.getEdad());
        r.put("fechaDeIngreso", empleado.getFechaDeIngreso());
        r.put("puesto", empleado.getPuesto());
        r.put("salario", empleado.getSalario());
        r.put("correo", empleado.getUsuario() == null ? null : empleado.getUsuario().getCorreo());
        return r;
    }

    public static Map<String, Object> ticket(Ticket ticket) {
        if (ticket == null) {
            return null;
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("idTicket", ticket.getIdTicket());
        r.put("titulo", ticket.getTitulo());
        r.put("descripcion", ticket.getDescripcion());
        r.put("observaciones", ticket.getObservaciones());
        r.put("fechaCreacion", ticket.getFechaCreacion());
        r.put("estado", ticket.getEstado());
        r.put("prioridad", ticket.getPrioridad());
        Cliente solicitante = ticket.getSolicitante();
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("idCliente", solicitante == null ? null : solicitante.getIdCliente());
        s.put("cedula", solicitante == null ? null : solicitante.getCedula());
        s.put("telefono", solicitante == null ? null : solicitante.getTelefono());
        s.put("correo", solicitante == null || solicitante.getUsuario() == null ? null : solicitante.getUsuario().getCorreo());
        r.put("solicitante", s);
        return r;
    }

    public static Map<String, Object> mensaje(String mensaje) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("mensaje", mensaje);
        return r;
    }
}
