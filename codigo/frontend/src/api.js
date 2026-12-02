// Cliente HTTP del backend. Cada función corresponde a una operación de las fachadas Service.
async function llamar(metodo, ruta, cuerpo) {
  try {
    const respuesta = await fetch(`/api${ruta}`, {
      method: metodo,
      headers: cuerpo ? { 'Content-Type': 'application/json' } : undefined,
      body: cuerpo ? JSON.stringify(cuerpo) : undefined,
    });
    const texto = await respuesta.text();
    let datos = null;
    try { datos = texto ? JSON.parse(texto) : null; } catch { datos = null; }
    return { ok: respuesta.ok, estado: respuesta.status, datos };
  } catch {
    return { ok: false, estado: 0, datos: null };
  }
}

export const api = {
  // Módulo 1 – AutorizacionUsuarioService
  iniciarSesion: (correo, contraseña) => llamar('POST', '/autorizacion/iniciar-sesion', { correo, contraseña }),
  registrarUsuarioCliente: (datos) => llamar('POST', '/autorizacion/registro', datos),
  // Módulo 2 – PortalClienteService
  getDatosCliente: (idUsuario) => llamar('GET', `/portal-cliente/cliente?idUsuario=${idUsuario}`),
  crearCliente: (datos) => llamar('POST', '/portal-cliente/cliente', datos),
  crearSolicitudCliente: (datos) => llamar('POST', '/portal-cliente/solicitudes', datos),
  reportarProblemaSitioWeb: (idCliente, descripcion) => llamar('POST', '/portal-cliente/reportes', { idCliente, descripcion }),
  solicitarRegistroDominio: (datos) => llamar('POST', '/portal-cliente/registro-dominio', datos),
  // Módulo 3 – GestionClienteService
  consultarClientes: () => llamar('GET', '/gestion-clientes/clientes'),
  modificarCliente: (datos) => llamar('PUT', '/gestion-clientes/clientes', datos),
  // Módulo 4 – GestionEmpleadoService
  consultarEmpleados: () => llamar('GET', '/gestion-empleados/empleados'),
  crearEmpleado: (datos) => llamar('POST', '/gestion-empleados/empleados', datos),
  // Módulo 5 – GestionUsuarioService
  crearUsuario: (datos) => llamar('POST', '/gestion-usuarios/usuarios', datos),
  // Módulo 6 – ServicioTecnicoService
  consultarTickets: () => llamar('GET', '/servicio-tecnico/tickets'),
  consultarDetallesTicket: (id) => llamar('GET', `/servicio-tecnico/tickets/${id}`),
  escalarTicket: (id) => llamar('POST', `/servicio-tecnico/tickets/${id}/escalar`),
  completarTicket: (id) => llamar('POST', `/servicio-tecnico/tickets/${id}/completar`),
};

// Mensaje para la ventana emergente según el tipo de error (diagramas de actividades)
export function mensajeError(r, porDefecto) {
  if (r.estado === 0) return 'No hay conexión con el servidor, intenta más tarde.';
  if (r.estado === 503) return 'Ocurrió un error en la base de datos, intenta más tarde.';
  return r.datos?.mensaje || porDefecto;
}
