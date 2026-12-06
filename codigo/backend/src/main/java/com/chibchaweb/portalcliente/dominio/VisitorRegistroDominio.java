package com.chibchaweb.portalcliente.dominio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.springframework.web.util.HtmlUtils;

/**
 * Visitante concreto (patrón Visitor) que convierte un {@link RegistroDominio} a XML y lo envía a los
 * registradores de dominio.
 *
 * <p>Mientras no exista la integración con un registrador real, el envío deja el archivo XML en la carpeta
 * indicada por la propiedad del sistema {@code chibchaweb.registradores.dir} (por defecto
 * {@code ./registradores}).</p>
 */
public class VisitorRegistroDominio implements DominioVisitor {

    /** Constructor sin estado: el visitante no guarda datos entre visitas. */
    public VisitorRegistroDominio() {
    }

    /**
     * Convierte el registro a XML y lo deja en la carpeta de los registradores. Los textos se escapan con
     * {@link HtmlUtils#htmlEscape} de Spring para que caracteres como {@code &} o {@code <} no rompan el XML.
     *
     * @param dominio registro de dominio aprobado
     * @throws IllegalStateException si no se pudo escribir el archivo
     */
    @Override
    public void visitar(RegistroDominio dominio) {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<registroDominio>\n"
                + "  <nombreDominio>" + HtmlUtils.htmlEscape(Objects.toString(dominio.getNombreDominio(), ""), "UTF-8") + "</nombreDominio>\n"
                + "  <propietario>\n"
                + "    <nombreCompleto>" + HtmlUtils.htmlEscape(Objects.toString(dominio.getNombreCompleto(), ""), "UTF-8") + "</nombreCompleto>\n"
                + "    <correo>" + HtmlUtils.htmlEscape(Objects.toString(dominio.getCorreo(), ""), "UTF-8") + "</correo>\n"
                + "    <telefono>" + HtmlUtils.htmlEscape(Objects.toString(dominio.getTelefono(), ""), "UTF-8") + "</telefono>\n"
                + "  </propietario>\n"
                + "  <fechaSolicitud>" + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "</fechaSolicitud>\n"
                + "</registroDominio>\n";
        Path carpeta = Path.of(System.getProperty("chibchaweb.registradores.dir", "registradores"));
        String archivo = "registro_" + dominio.getNombreDominio().replaceAll("[^a-zA-Z0-9.-]", "_") + "_" + System.currentTimeMillis() + ".xml";
        try {
            Files.createDirectories(carpeta);
            Files.writeString(carpeta.resolve(archivo), xml, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo enviar el archivo XML al registrador de dominios", e);
        }
    }
}
