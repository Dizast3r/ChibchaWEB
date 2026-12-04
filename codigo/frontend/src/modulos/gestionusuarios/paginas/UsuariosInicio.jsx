import { UserPlus, Users, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Encabezado } from '../../../comun/estructura.jsx';
import { Modulo } from '../Modulo.jsx';

/** Página de inicio del administrador de usuarios. */
export function UsuariosInicio() {
  return (
    <Modulo>
      <Encabezado miga="Gestión de usuarios / Inicio" titulo="Gestión de usuarios" subtitulo="Selecciona la acción que deseas realizar." />
      <div className="rejilla-2">
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><UserPlus size={17} /></div>
          <h2>Crear usuario</h2>
          <p>Registra una cuenta nueva y asígnale el rol del empleado.</p>
          <Link className="boton" to="/usuarios/crear">Crear <ChevronRight size={14} /></Link>
        </div>
        <div className="tarjeta tarjeta-accion" style={{ opacity: 0.55 }}>
          <div className="icono"><Users size={17} /></div>
          <h2>Consultar usuarios</h2>
          <p>Caso de uso no incluido en esta entrega.</p>
          <button className="boton secundario" disabled>No disponible</button>
        </div>
      </div>
    </Modulo>
  );
}
