# ChibchaWEB

Proyecto del semestre de Fundamentos de Ingeniería de Software, realizado por Jorge Miguel Méndez Barón y Edgar Julián Roldán Rojas.

ChibchaWeb es una plataforma web para una empresa de "hosting": registro de clientes y de dominios, solicitudes de planes de "hosting", gestión de empleados y usuarios, y soporte técnico con "tickets".

## Contenido de la carpeta

| Carpeta o archivo | Qué contiene |
|---|---|
| `Modelado_Funcional_Estructural_ChibchaWeb.pdf` | Documento del proyecto (versión vigente): modelo funcional (requerimientos, casos de uso, diagramas de actividades), modelo estructural (diagramas de clases sin y con "Service", "Mapper" y DTOs, patrones de diseño y modelo relacional), mapas de navegación y bocetos, y tecnologías usadas. |
| `Modelado_Funcional_Estructural_ChibchaWeb.docx` | El mismo documento en Word, para editarlo. |
| `Modelo Enterprise/` | Proyecto de Enterprise Architect (`ChibchaWeb Modelo.eapx`) con todos los diagramas UML, y `Estructural.xml`, la exportación XMI del modelo estructural. |
| `codigo/` | Código del sistema: "backend" en Java 17 con Spring Boot, "frontend" en React y base de datos PostgreSQL. Las instrucciones para ejecutarlo están en `codigo/README.md`. |

## Ejecutar el sistema

Con Docker Desktop abierto, desde la carpeta `codigo`:

```
docker compose up --build
```

Luego se abre http://localhost:5173 en el navegador.

Las versiones anteriores de los documentos quedan en el historial de Git.
