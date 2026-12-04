import { llamar } from '../../comun/http.js';

/** Operaciones de GestionClienteService. */
export const api = {
  consultarClientes: () => llamar('GET', '/gestion-clientes/clientes'),
  consultarSolicitudesCliente: (idCliente) => llamar('GET', `/gestion-clientes/clientes/${idCliente}/solicitudes`),
  modificarCliente: (datos) => llamar('PUT', '/gestion-clientes/clientes', datos),
};
