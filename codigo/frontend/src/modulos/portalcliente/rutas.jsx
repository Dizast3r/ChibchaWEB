import { PortalInicio } from './paginas/PortalInicio.jsx';
import { NuevaSolicitud } from './paginas/NuevaSolicitud.jsx';
import { ReportarProblema } from './paginas/ReportarProblema.jsx';

/** Rutas del portal del cliente. */
export const rutasPortalCliente = [
  { path: '/cliente', element: <PortalInicio /> },
  { path: '/cliente/nueva-solicitud', element: <NuevaSolicitud /> },
  { path: '/cliente/reportar-problema', element: <ReportarProblema /> },
];
