import { llamar } from '../../comun/http.js';

/** Operaciones de GestionUsuarioService. */
export const api = {
  // El cuerpo es un CredencialesRegistroDTO: correo, contraseña y nombre del rol.
  crearUsuario: ({ correo, contraseña, rol }) => llamar('POST', '/gestion-usuarios/usuarios', { correo, contraseña, nombreRol: rol }),
};
