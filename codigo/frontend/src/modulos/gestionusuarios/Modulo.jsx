import { Home, UserPlus, Users } from 'lucide-react';
import { EstructuraModulo } from '../../comun/estructura.jsx';

export const MENU = [
  { texto: 'Inicio', ruta: '/usuarios', Icono: Home, fin: true },
  { texto: 'Crear usuario', ruta: '/usuarios/crear', Icono: UserPlus },
  { texto: 'Consultar usuarios', Icono: Users, deshabilitado: true },
];
// Roles que puede tomar un empleado (jerarquía de actores); se cargan en la base de datos inicial

export const ROLES = ['Técnico', 'Gestor de clientes', 'Gestor de empleados', 'Administrador'];

export function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Gestión de Usuarios" etiqueta="Gestión de usuarios" menu={MENU}
      acompana="Crea las cuentas de usuario de los empleados con el rol que les corresponde.">
      {children}
    </EstructuraModulo>
  );
}
