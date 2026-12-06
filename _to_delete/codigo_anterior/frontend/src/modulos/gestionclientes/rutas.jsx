import { GestionClientesInicio } from './paginas/GestionClientesInicio.jsx';
import { ConsultarClientes } from './paginas/ConsultarClientes.jsx';
import { ModificarCliente } from './paginas/ModificarCliente.jsx';

/** Rutas del gestor de clientes. */
export const rutasGestionClientes = [
  { path: '/gestion-clientes', element: <GestionClientesInicio /> },
  { path: '/gestion-clientes/consultar', element: <ConsultarClientes /> },
  { path: '/gestion-clientes/modificar', element: <ModificarCliente /> },
];
