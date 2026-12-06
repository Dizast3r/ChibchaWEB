import { createContext, useContext, useState } from 'react';

// Ruta de inicio de cada módulo según el permiso (moduloAccesible) del rol del usuario
export const RUTA_MODULO = {
  'Portal de Cliente': '/cliente',
  'Gestión de Clientes': '/gestion-clientes',
  'Gestión de Empleados': '/rrhh',
  'Gestión de Usuarios': '/usuarios',
  'Servicio Técnico': '/soporte',
};

const Contexto = createContext(null);

export function ProveedorSesion({ children }) {
  const [usuario, setUsuario] = useState(() => {
    try { return JSON.parse(sessionStorage.getItem('chibchaweb.usuario')); } catch { return null; }
  });
  const iniciar = (u) => { sessionStorage.setItem('chibchaweb.usuario', JSON.stringify(u)); setUsuario(u); };
  const cerrar = () => { sessionStorage.removeItem('chibchaweb.usuario'); setUsuario(null); };
  return <Contexto.Provider value={{ usuario, iniciar, cerrar }}>{children}</Contexto.Provider>;
}

export const useSesion = () => useContext(Contexto);

/** Nombres de los módulos a los que el rol del usuario tiene permiso (Permiso.moduloAccesible). */
export function modulosPermitidos(usuario) {
  return (usuario?.rol?.permisos || []).map((permiso) => permiso.moduloAccesible);
}

/** Ruta de inicio del primer módulo al que el usuario tiene permiso. */
export function rutaSegunRol(usuario) {
  return RUTA_MODULO[modulosPermitidos(usuario)[0]] || '/';
}
