import { Server, Globe, LifeBuoy } from 'lucide-react';

/** Panel verde de las pantallas de registro e inicio de sesión. */
export default function PanelAcceso({ titulo, texto }) {
  return (
    <div className="panel-acceso">
      <div className="etiqueta">Tu portal Chibcha Web</div>
      <h2>{titulo}</h2>
      <p>{texto}</p>
      <ul>
        <li><span><Server size={15} /></span> Hosting y dominios</li>
        <li><span><Globe size={15} /></span> Registro y transferencia</li>
        <li><span><LifeBuoy size={15} /></span> Reportes de servicio</li>
      </ul>
      <div className="pie">Chibcha Web · Cerca de tus proyectos</div>
    </div>
  );
}
