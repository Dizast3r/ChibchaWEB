import { Home, Ticket } from 'lucide-react';
import { EstructuraModulo } from '../../comun/estructura.jsx';

export const MENU = [
  { texto: 'Inicio', ruta: '/soporte', Icono: Home, fin: true },
  { texto: 'Gestión de tickets', ruta: '/soporte/tickets', Icono: Ticket },
];

export const COLOR_PRIORIDAD = { ALTA: 'roja', MEDIO: 'naranja', BAJA: '' };

export const COLOR_ESTADO = { PENDIENTE: 'naranja', COMPLETADO: '', CANCELADA: 'gris' };

export function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Servicio Técnico" etiqueta="Servicio técnico" menu={MENU}
      acompana="Revisa los tickets de los clientes, escálalos o márcalos como completados.">
      {children}
    </EstructuraModulo>
  );
}
