import { Users, UserPen, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Encabezado } from '../../../comun/estructura.jsx';
import { Modulo } from '../Modulo.jsx';

/** Página de inicio del gestor de clientes. */
export function GestionClientesInicio() {
  return (
    <Modulo>
      <Encabezado miga="Gestión de clientes / Inicio" titulo="Gestión de clientes" subtitulo="Selecciona la acción que deseas realizar." />
      <div className="rejilla-2">
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><Users size={17} /></div>
          <h2>Consultar clientes</h2>
          <p>Revisa la información de los clientes registrados en modo solo lectura.</p>
          <Link className="boton" to="/gestion-clientes/consultar">Consultar <ChevronRight size={14} /></Link>
        </div>
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><UserPen size={17} /></div>
          <h2>Modificar cliente</h2>
          <p>Busca un cliente por su cédula y actualiza sus datos autorizados.</p>
          <Link className="boton secundario" to="/gestion-clientes/modificar">Modificar <ChevronRight size={14} /></Link>
        </div>
      </div>
    </Modulo>
  );
}
