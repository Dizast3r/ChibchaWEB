package com.chibchaweb.portalcliente.service;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.PaqueteHosting;
import com.chibchaweb.gestiondecliente.dominio.PlanDePago;
import com.chibchaweb.gestiondecliente.dominio.SolicitudCliente;
import java.util.UUID;

/**
 * Contrato de los servicios del portal del cliente: crear el perfil del cliente, solicitar hosting,
 * consultar sus datos, reportar problemas del sitio web y solicitar el registro de un dominio.
 */
public interface PortalClienteService {

    /**
     * Registra el perfil del cliente asociado al usuario y devuelve el cliente creado.
     * El parámetro tarjeta trae los datos de la tarjeta en el formato "numeroTarjeta;MM/AA;codigoSeguridad".
     */
    Cliente crearCliente(String cedula, String direccion, String tarjeta, String telefono, String urlSitioWeb, UUID idUsuario);

    /** Registra la solicitud de hosting con el paquete y el plan de pago elegidos y devuelve la solicitud creada. */
    SolicitudCliente crearSolicitudCliente(Cliente cliente, PaqueteHosting paqueteHosting, PlanDePago planDePago);

    /** Devuelve los datos del cliente asociado al usuario (null si el usuario aún no tiene perfil de cliente). */
    Cliente getDatosCliente(UUID idUsuario);

    /** Registra el reporte de un problema del sitio web del cliente; devuelve true si se registró. */
    boolean reportarProblemaSitioWeb(UUID idCliente, String descripcion);

    /**
     * Registra la solicitud de registro de dominio con los datos del propietario. Devuelve true si la solicitud
     * fue aprobada y procesada, y false si fue rechazada.
     */
    boolean solicitarRegistroDominio(String correo, String nombreCompleto, String nombreDominio, String telefono);
}
