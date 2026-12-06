import { llamar } from '../../comun/http.js';

/** Operaciones de PortalClienteService. */
export const api = {
  getDatosCliente: (idUsuario) => llamar('GET', `/portal-cliente/cliente?idUsuario=${idUsuario}`),
  crearCliente: (datos) => llamar('POST', '/portal-cliente/cliente', datos),
  crearSolicitudCliente: (datos) => llamar('POST', '/portal-cliente/solicitudes', datos),
  reportarProblemaSitioWeb: (idCliente, descripcion) => llamar('POST', '/portal-cliente/reportes', { idCliente, descripcion }),
  solicitarRegistroDominio: (datos) => llamar('POST', '/portal-cliente/registro-dominio', datos),
  buscarTicketsCliente: (idCliente) => llamar('GET', `/portal-cliente/tickets?idCliente=${idCliente}`),
};
