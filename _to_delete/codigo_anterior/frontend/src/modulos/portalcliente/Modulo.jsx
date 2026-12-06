import { Home, Plus, LifeBuoy } from 'lucide-react';
import { useEffect, useState } from 'react';
import { EstructuraModulo } from '../../comun/estructura.jsx';
import { mensajeError } from '../../comun/http.js';
import { useSesion } from '../../comun/sesion.jsx';
import { api } from './api.js';

export const MENU = [
  { texto: 'Inicio', ruta: '/cliente', Icono: Home, fin: true },
  { texto: 'Nueva solicitud', ruta: '/cliente/nueva-solicitud', Icono: Plus },
  { texto: 'Mis tickets', ruta: '/cliente/reportar-problema', Icono: LifeBuoy },
];

export const PAQUETES = ['Chibcha Oro', 'Chibcha Plata', 'Chibcha Platino'];

export const PLANES = ['MENSUAL', 'TRIMESTRAL', 'SEMESTRAL', 'ANUAL'];

export function Portal({ children }) {
  return (
    <EstructuraModulo modulo="Portal de Cliente" etiqueta="Portal del cliente" menu={MENU}
      acompana="Desde aquí puedes solicitar tus servicios y reportar problemas de tu sitio.">
      {children}
    </EstructuraModulo>
  );
}

/** Carga el perfil de cliente del usuario (getDatosCliente). */
export function useCliente() {
  const { usuario } = useSesion();
  const [estado, setEstado] = useState({ cargando: true, cliente: null, error: null });
  useEffect(() => {
    if (!usuario) return;
    api.getDatosCliente(usuario.idUsuario).then((r) => {
      if (r.ok || r.estado === 204) setEstado({ cargando: false, cliente: r.datos, error: null });
      else setEstado({ cargando: false, cliente: null, error: mensajeError(r, 'No se pudieron cargar tus datos') });
    });
  }, [usuario]);
  return [estado, (cliente) => setEstado({ cargando: false, cliente, error: null })];
}

export const COLOR_ESTADO_TICKET = { PENDIENTE: 'naranja', COMPLETADO: '', CANCELADA: 'gris' };

/** Carga los tickets que ha reportado el cliente (consultarTicketsCliente). */
export function useTicketsCliente(cliente) {
  const [tickets, setTickets] = useState(null);
  const [error, setError] = useState(null);
  const cargar = () => {
    if (!cliente) return;
    api.consultarTicketsCliente(cliente.idCliente).then((r) => {
      if (r.ok) { setTickets(r.datos); setError(null); } else setError(mensajeError(r, 'No se pudieron cargar tus tickets'));
    });
  };
  useEffect(cargar, [cliente]);
  return { tickets, error, recargar: cargar };
}
