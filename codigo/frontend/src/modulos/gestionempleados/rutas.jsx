import { RrhhInicio } from './paginas/RrhhInicio.jsx';
import { ConsultarEmpleados } from './paginas/ConsultarEmpleados.jsx';
import { CrearEmpleado } from './paginas/CrearEmpleado.jsx';

/** Rutas del gestor de empleados. */
export const rutasGestionEmpleados = [
  { path: '/rrhh', element: <RrhhInicio /> },
  { path: '/rrhh/consultar', element: <ConsultarEmpleados /> },
  { path: '/rrhh/crear', element: <CrearEmpleado /> },
];
