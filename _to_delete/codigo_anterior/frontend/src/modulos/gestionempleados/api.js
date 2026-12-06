import { llamar } from '../../comun/http.js';

/** Operaciones de GestionEmpleadoService. */
export const api = {
  consultarEmpleados: () => llamar('GET', '/gestion-empleados/empleados'),
  crearEmpleado: (datos) => llamar('POST', '/gestion-empleados/empleados', datos),
};
