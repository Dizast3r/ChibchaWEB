import { Users, UserPlus, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Encabezado } from '../../../comun/estructura.jsx';
import { Modulo } from '../Modulo.jsx';

/** Página de inicio del gestor de empleados. */
export function RrhhInicio() {
  return (
    <Modulo>
      <Encabezado miga="Recursos humanos / Inicio" titulo="Gestión de empleados" subtitulo="Selecciona la acción que deseas realizar." />
      <div className="rejilla-2">
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><Users size={17} /></div>
          <h2>Consultar empleados</h2>
          <p>Revisa la información de los empleados registrados en modo solo lectura.</p>
          <Link className="boton" to="/rrhh/consultar">Consultar <ChevronRight size={14} /></Link>
        </div>
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><UserPlus size={17} /></div>
          <h2>Crear empleado</h2>
          <p>Registra un nuevo empleado con su edad, fecha de ingreso, cargo y salario.</p>
          <Link className="boton secundario" to="/rrhh/crear">Crear <ChevronRight size={14} /></Link>
        </div>
      </div>
    </Modulo>
  );
}
