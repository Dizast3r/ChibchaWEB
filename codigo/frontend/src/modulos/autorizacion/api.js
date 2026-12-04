import { llamar } from '../../comun/http.js';

/** Operaciones de AutorizacionUsuarioService. Ambas envían un CredencialesDTO ({ correo, contraseña }). */
export const api = {
  iniciarSesion: (correo, contraseña) => llamar('POST', '/autorizacion/iniciar-sesion', { correo, contraseña }),
  registrarUsuarioCliente: ({ correo, contraseña }) => llamar('POST', '/autorizacion/registro', { correo, contraseña }),
};
