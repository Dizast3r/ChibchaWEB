import { llamar } from '../../comun/http.js';

/** Operaciones de ServicioTecnicoService. */
export const api = {
  consultarTickets: () => llamar('GET', '/servicio-tecnico/tickets'),
  consultarDetallesTicket: (id) => llamar('GET', `/servicio-tecnico/tickets/${id}`),
  escalarTicket: (id) => llamar('POST', `/servicio-tecnico/tickets/${id}/escalar`),
  completarTicket: (id) => llamar('POST', `/servicio-tecnico/tickets/${id}/completar`),
};
