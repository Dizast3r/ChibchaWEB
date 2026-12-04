import { SoporteInicio } from './paginas/SoporteInicio.jsx';
import { GestionTickets } from './paginas/GestionTickets.jsx';

/** Rutas del técnico de soporte. */
export const rutasServicioTecnico = [
  { path: '/soporte', element: <SoporteInicio /> },
  { path: '/soporte/tickets', element: <GestionTickets /> },
];
