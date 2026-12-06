import { llamar } from '../../comun/http.js';

/** Operaciones de GestionUsuarioService. */
export const api = {
  crearUsuario: (datos) => llamar('POST', '/gestion-usuarios/usuarios', datos),
};
