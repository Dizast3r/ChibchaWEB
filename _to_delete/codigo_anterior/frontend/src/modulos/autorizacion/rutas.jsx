import Inicio from './paginas/Inicio.jsx';
import Registro from './paginas/Registro.jsx';
import IniciarSesion from './paginas/IniciarSesion.jsx';

/** Rutas públicas: inicio, registro e inicio de sesión. */
export const rutasAutorizacion = [
  { path: '/', element: <Inicio /> },
  { path: '/registro', element: <Registro /> },
  { path: '/iniciar-sesion', element: <IniciarSesion /> },
];
