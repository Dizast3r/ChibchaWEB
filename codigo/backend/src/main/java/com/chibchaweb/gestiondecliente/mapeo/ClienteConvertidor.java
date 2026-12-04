package com.chibchaweb.gestiondecliente.mapeo;

import com.chibchaweb.gestiondecliente.dominio.Cliente;
import com.chibchaweb.gestiondecliente.dominio.TarjetaCredito;
import com.chibchaweb.gestiondecliente.dtos.ClienteDTO;
import com.chibchaweb.gestiondecliente.dtos.TarjetaCreditoDTO;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Convierte clientes y tarjetas del dominio en sus DTO.
 *
 * <p>Aquí se decide qué datos de la tarjeta pueden salir del servidor: el número se enmascara y el código
 * de seguridad no se copia. No accede a la base de datos; eso lo hacen {@link ClienteMapper} y
 * {@link TarjetaCreditoMapper}.</p>
 */
@Component
public class ClienteConvertidor {

    /**
     * @param cliente cliente del dominio; puede ser {@code null}
     * @return el DTO del cliente, o {@code null}
     */
    public ClienteDTO aDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        ClienteDTO dto = new ClienteDTO();
        dto.setIdCliente(cliente.getIdCliente());
        dto.setCedula(cliente.getCedula());
        dto.setNombres(cliente.getNombres());
        dto.setApellidos(cliente.getApellidos());
        dto.setDireccion(cliente.getDireccion());
        dto.setTelefono(cliente.getTelefono());
        dto.setUrlSitioWeb(cliente.getUrlSitioWeb());
        dto.setCorreo(cliente.getUsuario() == null ? null : cliente.getUsuario().getCorreo());
        dto.setTarjeta(aDTO(cliente.getTarjeta()));
        return dto;
    }

    /**
     * @param clientes clientes del dominio
     * @return la lista convertida, en el mismo orden
     */
    public List<ClienteDTO> aDTO(List<Cliente> clientes) {
        return clientes.stream().map(this::aDTO).toList();
    }

    /**
     * @param tarjeta tarjeta del dominio; puede ser {@code null}
     * @return el DTO de la tarjeta con el número enmascarado, o {@code null}
     */
    public TarjetaCreditoDTO aDTO(TarjetaCredito tarjeta) {
        if (tarjeta == null) {
            return null;
        }
        TarjetaCreditoDTO dto = new TarjetaCreditoDTO();
        dto.setIdTarjetaCredito(tarjeta.getIdTarjetaCredito());
        // La franquicia se deduce de la subclase: TarjetaVisa -> "Visa".
        dto.setFranquicia(tarjeta.getClass().getSimpleName().replace("Tarjeta", ""));
        dto.setNumeroTarjeta(enmascarar(tarjeta.getNumeroTarjeta()));
        dto.setFechaExpiracion(tarjeta.getFechaExpiracion());
        return dto;
    }

    /** Deja visibles solo los últimos cuatro dígitos del número. */
    private static String enmascarar(String numero) {
        return numero == null || numero.length() < 4 ? "****" : "**** " + numero.substring(numero.length() - 4);
    }
}
