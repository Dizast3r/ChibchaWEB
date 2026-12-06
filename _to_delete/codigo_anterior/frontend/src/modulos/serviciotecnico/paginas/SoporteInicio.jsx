import { Ticket, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Encabezado } from '../../../comun/estructura.jsx';
import { Modulo } from '../Modulo.jsx';

/** Página de inicio del técnico de soporte. */
export function SoporteInicio() {
  return (
    <Modulo>
      <Encabezado miga="Servicio técnico / Inicio" titulo="Servicio técnico" subtitulo="Gestiona los problemas reportados por los clientes." />
      <div className="rejilla-2">
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><Ticket size={17} /></div>
          <h2>Gestión de tickets</h2>
          <p>Consulta los tickets actuales, fíltralos por prioridad, escálalos o márcalos como completados.</p>
          <Link className="boton" to="/soporte/tickets">Ver tickets <ChevronRight size={14} /></Link>
        </div>
      </div>
    </Modulo>
  );
}
