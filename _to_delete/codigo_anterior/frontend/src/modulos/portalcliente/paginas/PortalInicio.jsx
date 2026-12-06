import { LifeBuoy, Globe, Server, UserRound, ShieldCheck, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { CajaInfo } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { Portal } from '../Modulo.jsx';

/** Página de inicio del portal del cliente. */
export function PortalInicio() {
  return (
    <Portal>
      <Encabezado miga="Portal / Inicio" titulo="Bienvenido a tu portal" subtitulo="Selecciona lo que deseas hacer hoy en Chibcha Web." />
      <div className="rejilla-2" style={{ marginBottom: 20 }}>
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><Globe size={17} /></div>
          <h2>Nueva solicitud de hosting y dominio</h2>
          <p>Elige un paquete de hosting y solicita el registro de tu dominio.</p>
          <Link className="boton" to="/cliente/nueva-solicitud">Iniciar solicitud <ChevronRight size={14} /></Link>
        </div>
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><LifeBuoy size={17} /></div>
          <h2>Reportar problemas en tu sitio web</h2>
          <p>Cuéntanos qué está fallando para que el servicio técnico pueda ayudarte.</p>
          <Link className="boton secundario" to="/cliente/reportar-problema">Reportar problema <ChevronRight size={14} /></Link>
        </div>
      </div>
      <div className="tarjeta">
        <CajaInfo titulo="¿Cómo funciona una nueva solicitud?">
          Primero eliges tu paquete y la periodicidad de pago, luego ingresas los datos del propietario del dominio y, por último, la solicitud pasa a validación.
        </CajaInfo>
        <div className="pasos-flujo">
          <span><Server size={15} /> Elige paquete y método de pago</span>
          <span><UserRound size={15} /> Datos del propietario</span>
          <span><ShieldCheck size={15} /> Validación del dominio</span>
        </div>
      </div>
    </Portal>
  );
}
