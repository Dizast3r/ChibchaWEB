import { Home, Users, UserPen } from 'lucide-react';
import { useEffect, useState } from 'react';
import { EstructuraModulo } from '../../comun/estructura.jsx';
import { api } from './api.js';

export const MENU = [
  { texto: 'Inicio', ruta: '/gestion-clientes', Icono: Home, fin: true },
  { texto: 'Consultar clientes', ruta: '/gestion-clientes/consultar', Icono: Users },
  { texto: 'Modificar cliente', ruta: '/gestion-clientes/modificar', Icono: UserPen },
];

export function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Gestión de Clientes" etiqueta="Gestión de clientes" menu={MENU}
      acompana="Consulta la información de los clientes y procesa sus solicitudes de modificación.">
      {children}
    </EstructuraModulo>
  );
}

export function useClientes(setVentana, volver) {
  const [clientes, setClientes] = useState(null);
  useEffect(() => {
    api.consultarClientes().then((r) => {
      if (r.ok) setClientes(r.datos);
      else setVentana({ tipo: 'error', titulo: 'No se pudo consultar', mensaje: 'No se pudieron consultar los clientes, intenta más tarde.',
        botones: [{ texto: 'Cerrar', secundario: true, accion: volver }] });
    });
  }, []);
  return clientes;
}
