import { Link } from 'react-router-dom';
import { ArrowRight, Globe, Server, ArrowLeftRight, LifeBuoy, Sprout, Building2, Check } from 'lucide-react';
import { EstructuraPublica } from '../estructura.jsx';

/** AUTH-01 Inicializar GUI: página de inicio con la información general de la empresa. */
export default function Inicio() {
  return (
    <EstructuraPublica>
      <section className="hero">
        <div>
          <div className="etiqueta">Bienvenido a Chibcha Web</div>
          <h1>Gestiona tu hosting.<br />Dale espacio a tus ideas.</h1>
          <p>Ingresa a tu panel de control para gestionar el dominio de tu sitio web, realizar solicitudes y contactar al servicio técnico.</p>
          <div className="botones">
            <Link className="boton" to="/iniciar-sesion"><ArrowRight size={14} /> Iniciar sesión</Link>
            <Link className="boton secundario" to="/registro">Registrarse</Link>
          </div>
          <small>Tu página de hosting 100% confiable</small>
        </div>
        <div className="panel-verde">
          <h3><Globe size={20} /> Tu espacio en la web</h3>
          <ul>
            <li><Server size={15} /> Hosting para tu sitio</li>
            <li><ArrowLeftRight size={15} /> Registro o transferencia de dominio</li>
            <li><LifeBuoy size={15} /> Soporte desde tu portal</li>
          </ul>
          <div className="chico">Únete a nuestra comunidad</div>
        </div>
      </section>
      <section className="rejilla-3">
        <div className="tarjeta tarjeta-publica" id="quienes-somos">
          <h3>Quiénes somos</h3>
          <Sprout size={16} color="#6b6a65" />
          <p>Chibcha Web reúne la gestión de hosting, dominios y solicitudes de servicio en un mismo portal.</p>
          <a className="enlace" href="#quienes-somos">Conoce Chibcha Web <ArrowRight size={12} /></a>
        </div>
        <div className="tarjeta tarjeta-publica" id="empresa">
          <h3>Sobre la empresa</h3>
          <Building2 size={16} color="#6b6a65" />
          <p>Consulta la información de la empresa y sus canales de contacto para conocer más sobre nuestros servicios.</p>
          <a className="enlace" href="#empresa">Información de la empresa <ArrowRight size={12} /></a>
        </div>
        <div className="tarjeta tarjeta-publica" id="paquetes">
          <h3>Qué ofrecemos</h3>
          <ul>
            <li><Check size={13} /> Chibcha Plata</li>
            <li><Check size={13} /> Chibcha Oro</li>
            <li><Check size={13} /> Chibcha Platino</li>
            <li><Check size={13} /> Entre otros servicios</li>
          </ul>
          <Link className="enlace" to="/registro">Explorar paquetes <ArrowRight size={12} /></Link>
        </div>
      </section>
      <footer className="pie-publico">
        <span>Chibcha Web · Portal de servicios</span>
        <span>Hosting · Dominios · Soporte</span>
      </footer>
    </EstructuraPublica>
  );
}
