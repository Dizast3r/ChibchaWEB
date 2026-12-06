package com.chibchaweb.portalcliente.servicios;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.portalcliente.dominio.PaqueteHosting;
import com.chibchaweb.portalcliente.dominio.SolicitudCliente;
import com.chibchaweb.serviciotecnico.dtos.TicketDTO;
import java.util.UUID;
import java.util.Vector;

/**
 * Fachada del portal del cliente: crear su perfil, solicitar hosting y registro de dominios, consultar sus
 * datos y sus tickets, y reportar problemas de su sitio web.
 */
public interface PortalClienteService {

    /**
     * Crea el perfil de cliente de un usuario, con su tarjeta de crédito.
     *
     * @param cedula      cédula (solo dígitos)
     * @param direccion   dirección de contacto
     * @param tarjeta     datos de la tarjeta en el formato {@code numero;MM/AA;codigo}
     * @param telefono    teléfono de contacto
     * @param urlSitioWeb URL del sitio web del cliente
     * @param idUsuario   usuario dueño del perfil
     * @param nombres     nombres del cliente
     * @param apellidos   apellidos del cliente
     * @return el cliente creado
     * @throws IllegalArgumentException si la tarjeta o algún dato no es válido
     * @throws IllegalStateException    si el usuario ya tiene perfil o la cédula ya está registrada
     */
    Cliente crearCliente(String cedula, String direccion, String tarjeta, String telefono, String urlSitioWeb, UUID idUsuario,
            String nombres, String apellidos);

    /**
     * Registra una solicitud de hosting y su solicitud de cobro, ambas pendientes.
     *
     * @param cliente        cliente que solicita (basta su identificador)
     * @param paqueteHosting paquete elegido (basta su nombre)
     * @param planDePago     plan de pago elegido
     * @return la solicitud registrada
     * @throws IllegalArgumentException si falta el paquete o el plan de pago
     * @throws IllegalStateException    si no se pudo registrar el cobro
     */
    SolicitudCliente crearSolicitudCliente(Cliente cliente, PaqueteHosting paqueteHosting, PlanDePago planDePago);

    /**
     * @param idCliente identificador del cliente
     * @return los tickets que ha reportado, del más reciente al más antiguo
     */
    Vector<TicketDTO> consultarTicketsCliente(UUID idCliente);

    /**
     * @param idUsuario identificador del usuario
     * @return su perfil de cliente, o {@code null} si aún no lo ha creado
     */
    Cliente getDatosCliente(UUID idUsuario);

    /**
     * Crea un ticket pendiente, de prioridad baja, con el problema que reporta el cliente.
     *
     * @param idCliente   cliente que reporta
     * @param descripcion descripción del problema (al menos 10 caracteres)
     * @return {@code true} si el ticket quedó registrado
     * @throws IllegalArgumentException si la descripción es muy corta
     */
    boolean reportarProblemaSitioWeb(UUID idCliente, String descripcion);

    /**
     * Solicita el registro de un dominio. Si se aprueba, crea el cobro del dominio y envía el registro, en
     * XML, a los registradores.
     *
     * @param correo         correo del cliente propietario
     * @param nombreCompleto nombre completo del propietario
     * @param nombreDominio  dominio solicitado
     * @param telefono       teléfono del propietario
     * @return {@code true} si la solicitud se aprobó; {@code false} si se rechazó
     * @throws IllegalStateException si no hay un cliente con ese correo o falla el envío
     */
    boolean solicitarRegistroDominio(String correo, String nombreCompleto, String nombreDominio, String telefono);
}
