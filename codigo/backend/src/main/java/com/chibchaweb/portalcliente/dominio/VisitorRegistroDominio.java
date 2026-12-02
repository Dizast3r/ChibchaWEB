package com.chibchaweb.portalcliente.dominio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Implementación concreta del visitante que procesa el registro de dominio (CLT-09): convierte el
 * RegistroDominio a XML y lo envía a los registradores de dominio. Mientras no exista la integración con un
 * registrador real, el envío deja el archivo XML en la carpeta configurada en la propiedad del sistema
 * "chibchaweb.registradores.dir" (por defecto ./registradores).
 */
public class VisitorRegistroDominio implements DominioVisitor {

    public VisitorRegistroDominio() {
    }

    /** Procesa el registro de dominio convirtiéndolo a XML y realizando el respectivo envío. */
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

    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }
}
