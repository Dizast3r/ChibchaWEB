import { UsuariosInicio } from './paginas/UsuariosInicio.jsx';
import { CrearUsuario } from './paginas/CrearUsuario.jsx';

/** Rutas del administrador de usuarios. */
export const rutasGestionUsuarios = [
  { path: '/usuarios', element: <UsuariosInicio /> },
  { path: '/usuarios/crear', element: <CrearUsuario /> },
];
