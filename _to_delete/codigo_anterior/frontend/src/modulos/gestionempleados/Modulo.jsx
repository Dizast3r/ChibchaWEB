import { Home, Users, UserPlus } from 'lucide-react';
import { EstructuraModulo } from '../../comun/estructura.jsx';

export const MENU = [
  { texto: 'Inicio', ruta: '/rrhh', Icono: Home, fin: true },
  { texto: 'Consultar empleados', ruta: '/rrhh/consultar', Icono: Users },
  { texto: 'Crear empleado', ruta: '/rrhh/crear', Icono: UserPlus },
];

export const pesos = (n) => new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }).format(n);

export function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Gestión de Empleados" etiqueta="Recursos humanos" menu={MENU}
      acompana="Consulta el personal de la empresa y registra nuevos empleados.">
      {children}
    </EstructuraModulo>
  );
}
