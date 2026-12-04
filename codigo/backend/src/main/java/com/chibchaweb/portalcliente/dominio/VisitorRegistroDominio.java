package com.chibchaweb.portalcliente.dominio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
    /** Constructor vacío; los datos se asignan con los métodos set. */
    public VisitorRegistroDominio() {
    }

    /**
     * Convierte el registro a XML y lo deja en la carpeta de los registradores.
     *
     * @param dominio registro de dominio aprobado
     * @throws IllegalStateException si no se pudo escribir el archivo
     */
    @Override
    public void visitar(RegistroDominio dominio) {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<registroDominio>\n"
                + "  <nombreDominio>" + escapar(dominio.getNombreDominio()) + "</nombreDominio>\n"
                + "  <propietario>\n"
                + "    <nombreCompleto>" + escapar(dominio.getNombreCompleto()) + "</nombreCompleto>\n"
                + "    <correo>" + escapar(dominio.getCorreo()) + "</correo>\n"
                + "    <telefono>" + escapar(dominio.getTelefono()) + "</telefono>\n"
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

    /** Escapa los caracteres especiales de XML. */
    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }
}
