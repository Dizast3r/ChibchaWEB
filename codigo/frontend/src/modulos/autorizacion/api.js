import { llamar } from '../../comun/http.js';

/** Operaciones de AutorizacionUsuarioService: iniciar sesión envía un CredencialesInicioDTO y registrarse un CredencialesRegistroDTO ({ correo, contraseña }); el servidor asigna el rol "Cliente". */
export const api = {
  iniciarSesion: (correo, contraseña) => llamar('POST', '/autorizacion/iniciar-sesion', { correo, contraseña }),
  registrarUsuarioCliente: ({ correo, contraseña }) => llamar('POST', '/autorizacion/registro', { correo, contraseña }),
};
