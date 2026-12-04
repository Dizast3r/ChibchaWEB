import { Navigate, useRoutes } from 'react-router-dom';
import { rutasAutorizacion } from './modulos/autorizacion/rutas.jsx';
import { rutasPortalCliente } from './modulos/portalcliente/rutas.jsx';
import { rutasGestionClientes } from './modulos/gestionclientes/rutas.jsx';
import { rutasGestionEmpleados } from './modulos/gestionempleados/rutas.jsx';
import { rutasGestionUsuarios } from './modulos/gestionusuarios/rutas.jsx';
import { rutasServicioTecnico } from './modulos/serviciotecnico/rutas.jsx';

/** Une las rutas que declara cada módulo; cualquier otra dirección vuelve al inicio. */
export default function App() {
  return useRoutes([
    ...rutasAutorizacion,
    ...rutasPortalCliente,
    ...rutasGestionClientes,
    ...rutasGestionEmpleados,
    ...rutasGestionUsuarios,
    ...rutasServicioTecnico,
    { path: '*', element: <Navigate to="/" replace /> },
  ]);
}
