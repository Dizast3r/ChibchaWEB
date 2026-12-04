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
public class ValidadorDominoServiceImp implements ValidacionDominioService {

    /** Correo con usuario, arroba, dominio y extensión. */
    static final String PATRON_CORREO = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";
    /** Teléfono de 7 a 15 dígitos, después de quitar espacios, paréntesis, guiones y el signo +. */
    static final String PATRON_TELEFONO = "^\\d{7,15}$";
    /** Dominio en minúsculas, por ejemplo {@code mitienda.com.co}. */
    static final String PATRON_DOMINIO = "^([a-z0-9](-?[a-z0-9])*\\.)+[a-z]{2,}$";

    /**
     * {@inheritDoc}
     *
     * @throws IllegalStateException si se interrumpe la espera de la respuesta del verificador
     */
    @Override
    public boolean validarSolicitudRegistroDominio(RegistroDominio registroDominio) {
        if (!tieneDatosValidos(registroDominio)) {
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

    /**
     * @param registro registro a revisar; puede ser {@code null}
     * @return {@code true} si todos los datos tienen un formato válido
     */
    boolean tieneDatosValidos(RegistroDominio registro) {
        return registro != null
                && registro.getNombreCompleto() != null && !registro.getNombreCompleto().isBlank()
                && registro.getCorreo() != null && registro.getCorreo().matches(PATRON_CORREO)
                && registro.getTelefono() != null && registro.getTelefono().replaceAll("[\\s+()-]", "").matches(PATRON_TELEFONO)
                && registro.getNombreDominio() != null && registro.getNombreDominio().trim().toLowerCase().matches(PATRON_DOMINIO);
    }
}
