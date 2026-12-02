import { Link, NavLink, Navigate, useNavigate } from 'react-router-dom';
import { CircleHelp, Info, LogOut } from 'lucide-react';
import { Logo } from './componentes.jsx';
import { useSesion, RUTA_MODULO } from './sesion.jsx';

/** Barra superior de las páginas públicas (inicio, registro e inicio de sesión). */
export function EstructuraPublica({ children }) {
  return (
    <div className="publica">
      <header className="barra-publica">
        <Link to="/"><Logo /></Link>
        <nav>
          <Link to="/">Inicio</Link>
          <a href="/#quienes-somos">Quiénes somos</a>
          <a href="/#empresa">Empresa</a>
          <a href="/#paquetes">Paquetes</a>
        </nav>
        <div className="acciones">
          <Link className="boton secundario pequeno" to="/iniciar-sesion">Iniciar sesión</Link>
          <Link className="boton pequeno" to="/registro">Registrarse</Link>
        </div>
      </header>
      <main>{children}</main>
    </div>
  );
}

/**
 * Estructura de los módulos internos: barra superior con el nombre del módulo y del usuario, menú lateral,
 * recuadro "Chibcha te acompaña" y cerrar sesión. Solo deja entrar al rol que tiene permiso sobre el módulo.
 */
export function EstructuraModulo({ modulo, etiqueta, menu, acompana, children }) {
  const { usuario, cerrar } = useSesion();
  const navegar = useNavigate();
  if (!usuario) return <Navigate to="/iniciar-sesion" replace />;
  if (!usuario.rol?.permisos?.includes(modulo)) {
    return <Navigate to={RUTA_MODULO[usuario.rol?.permisos?.[0]] || '/'} replace />;
  }
  const iniciales = usuario.correo.split('@')[0].replace(/[^a-zA-Z]/g, '').slice(0, 2).toUpperCase();
  return (
    <div className="app">
      <header className="barra-app">
        <Logo />
        <span className="modulo">{etiqueta}</span>
        <div className="usuario">
          <CircleHelp size={16} />
          <span>{usuario.correo}</span>
          <span className="avatar">{iniciales}</span>
        </div>
      </header>
      <div className="app-cuerpo">
        <aside className="lateral">
          <div className="titulo-seccion">{etiqueta}</div>
          {menu.map(({ texto, ruta, Icono, deshabilitado, fin }) =>
            deshabilitado ? (
              <span key={texto} className="item deshabilitado" title="Caso de uso no incluido en esta entrega">
                <Icono size={15} /> {texto}
              </span>
            ) : (
              <NavLink key={texto} to={ruta} end={fin} className={({ isActive }) => `item${isActive ? ' activo' : ''}`}>
                <Icono size={15} /> {texto}
              </NavLink>
            ),
          )}
          <div className="acompana">
            <div className="fila">
              <Info size={14} />
              <div><b>Chibcha te acompaña</b>{acompana}</div>
            </div>
          </div>
          <button type="button" className="salir" onClick={() => { cerrar(); navegar('/'); }}>
            <LogOut size={14} /> Cerrar sesión
          </button>
        </aside>
        <main className="contenido">{children}</main>
      </div>
    </div>
  );
}

export function Encabezado({ miga, titulo, subtitulo, derecha }) {
  return (
    <>
      <div className="miga">{miga}</div>
      <div className="encabezado-fila">
        <h1 className="titulo-pagina">{titulo}</h1>
        {derecha}
      </div>
      <p className="subtitulo">{subtitulo}</p>
    </>
  );
}
