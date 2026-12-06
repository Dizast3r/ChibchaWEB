package com.chibchaweb.portalcliente.servicios;

import com.chibchaweb.portalcliente.dominio.RegistroDominio;

/**
 * Servicio que decide si una solicitud de registro de dominio se aprueba. Separa esa decisión del portal
 * para poder cambiar el verificador sin tocar {@link PortalClienteServiceImp}.
 */
public interface ValidacionDominioService {

    /**
     * @param registroDominio datos del propietario y del dominio solicitado
     * @return {@code true} si la solicitud se aprueba; {@code false} si los datos no son válidos o el
     *         verificador la rechaza
     */
    boolean validarSolicitudRegistroDominio(RegistroDominio registroDominio);
}
