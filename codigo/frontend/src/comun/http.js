/**
 * Cliente HTTP compartido por los módulos. Cada módulo define en su propio api.js las rutas de su
 * fachada del backend y llama a esta función.
 *
 * @param {string} metodo verbo HTTP (GET, POST, PUT)
 * @param {string} ruta ruta relativa a /api
 * @param {object} [cuerpo] objeto que se envía como JSON
 * @returns {Promise<{ok: boolean, estado: number, datos: any}>} estado 0 si no hubo conexión
 */
export async function llamar(metodo, ruta, cuerpo) {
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

/**
 * Mensaje para la ventana emergente según el tipo de error. El backend responde los errores como
 * {@code {"mensaje": "..."}}.
 *
 * @param {{estado: number, datos: any}} r respuesta de {@link llamar}
 * @param {string} porDefecto mensaje si la respuesta no trae uno
 * @returns {string}
 */
export function mensajeError(r, porDefecto) {
  if (r.estado === 0) return 'No hay conexión con el servidor, intenta más tarde.';
  if (r.estado === 503) return 'Ocurrió un error en la base de datos, intenta más tarde.';
  return r.datos?.mensaje || porDefecto;
}
