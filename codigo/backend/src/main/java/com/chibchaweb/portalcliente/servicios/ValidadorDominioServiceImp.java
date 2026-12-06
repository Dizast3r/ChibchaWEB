package com.chibchaweb.portalcliente.servicios;

import com.chibchaweb.portalcliente.dominio.RegistroDominio;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;

/**
 * Implementación de {@link ValidacionDominioService}.
 *
 * <p>Primero revisa el formato de los datos (nombre, correo, teléfono y nombre del dominio). Si son
 * correctos, simula la respuesta del verificador externo de dominios, que aún no existe: espera un tiempo
 * (10 s por defecto, configurable con la propiedad del sistema {@code chibchaweb.validacion.espera.ms}) y
 * aprueba o rechaza la solicitud al azar.</p>
 */
@Service
public class ValidadorDominioServiceImp implements ValidacionDominioService {

    /**
     * {@inheritDoc}
     *
     * @throws IllegalStateException si se interrumpe la espera de la respuesta del verificador
     */
    @Override
    public boolean validarSolicitudRegistroDominio(RegistroDominio registroDominio) {
        boolean datosValidos = registroDominio != null
                && registroDominio.getNombreCompleto() != null && !registroDominio.getNombreCompleto().isBlank()
                && registroDominio.getCorreo() != null && registroDominio.getCorreo().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                && registroDominio.getTelefono() != null && registroDominio.getTelefono().replaceAll("[\\s+()-]", "").matches("^\\d{7,15}$")
                && registroDominio.getNombreDominio() != null
                && registroDominio.getNombreDominio().trim().toLowerCase().matches("^([a-z0-9](-?[a-z0-9])*\\.)+[a-z]{2,}$");
        if (!datosValidos) {
            return false;
        }
        try {
            Thread.sleep(Long.getLong("chibchaweb.validacion.espera.ms", 10_000L));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la validación del dominio", e);
        }
        return ThreadLocalRandom.current().nextBoolean();
    }
}
