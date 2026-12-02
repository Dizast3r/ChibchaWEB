import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Home, Users, UserPen, Search, CircleCheck, ChevronRight } from 'lucide-react';
import { EstructuraModulo, Encabezado } from '../estructura.jsx';
import { Boton, Campo, CajaInfo, Ventana, reglas, validar, useIntentos } from '../componentes.jsx';
import { api, mensajeError } from '../api.js';

const MENU = [
  { texto: 'Inicio', ruta: '/gestion-clientes', Icono: Home, fin: true },
  { texto: 'Consultar clientes', ruta: '/gestion-clientes/consultar', Icono: Users },
  { texto: 'Modificar cliente', ruta: '/gestion-clientes/modificar', Icono: UserPen },
];

function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Gestión de Clientes" etiqueta="Gestión de clientes" menu={MENU}
      acompana="Consulta la información de los clientes y procesa sus solicitudes de modificación.">
      {children}
    </EstructuraModulo>
  );
}

/** CGST-01 Inicializar GUI del gestor de clientes. */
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

function useClientes(setVentana, volver) {
  const [clientes, setClientes] = useState(null);
  useEffect(() => {
    api.consultarClientes().then((r) => {
      if (r.ok) setClientes(r.datos);
      else setVentana({ tipo: 'error', titulo: 'No se pudo consultar', mensaje: 'No se pudieron consultar los clientes, intenta más tarde.',
        botones: [{ texto: 'Cerrar', secundario: true, accion: volver }] });
    });
  }, []);
  return clientes;
}

/** CGST-02 Consultar datos de clientes (doble clic en un registro para consultar). */
export function ConsultarClientes() {
  const navegar = useNavigate();
  const [ventana, setVentana] = useState(null);
  const volver = () => navegar('/gestion-clientes');
  const clientes = useClientes(setVentana, volver);
  const [marcado, setMarcado] = useState(null);
  const [visto, setVisto] = useState(null);

  return (
    <Modulo>
      <Encabezado miga="Gestión de clientes / Consultar clientes" titulo="Consultar clientes" subtitulo="Selecciona un cliente y haz doble clic para ver su información."
        derecha={<Boton secundario icono="izquierda" onClick={volver}>Regresar</Boton>} />
      <div className="lista-detalle">
        <div className="tarjeta" style={{ padding: 18 }}>
          <div className="bloque-titulo" style={{ marginBottom: 14 }}>Clientes registrados <span>{clientes?.length ?? 0}</span></div>
          {clientes === null ? <div className="lista-vacia">Cargando…</div> : clientes.length === 0 ? <div className="lista-vacia">No hay clientes registrados.</div> :
            clientes.map((c) => (
              <div key={c.idCliente} className={`registro${marcado === c.idCliente ? ' activo' : ''}`}
                onClick={() => setMarcado(c.idCliente)} onDoubleClick={() => setVisto(c)}>
                <div><b>{c.correo}</b><small>C.C. {c.cedula}</small></div>
              </div>
            ))}
          <div className="pie-lista">Doble clic en un registro para consultar</div>
        </div>
        <div className="tarjeta">
          <h2>Información del cliente</h2>
          <p className="nota">Solo lectura.</p>
          {!visto ? <CajaInfo>Haz doble clic en un cliente de la lista para ver su información.</CajaInfo> : (
            <div className="campos">
              <Campo etiqueta="Correo electrónico"><input className="entrada" readOnly value={visto.correo} /></Campo>
              <Campo etiqueta="Cédula"><input className="entrada" readOnly value={visto.cedula} /></Campo>
              <Campo etiqueta="Teléfono"><input className="entrada" readOnly value={visto.telefono} /></Campo>
              <Campo etiqueta="URL del sitio web"><input className="entrada" readOnly value={visto.urlSitioWeb} /></Campo>
              <Campo etiqueta="Dirección" ancho><input className="entrada" readOnly value={visto.direccion} /></Campo>
              <Campo etiqueta="Tarjeta de crédito" ancho>
                <input className="entrada" readOnly value={visto.tarjeta ? `${visto.tarjeta.franquicia} ${visto.tarjeta.numeroTarjeta} · vence ${visto.tarjeta.fechaExpiracion}` : 'Sin tarjeta'} />
              </Campo>
            </div>
          )}
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}

/** CGST-03 Procesar solicitudes de modificación de perfil de cliente. */
export function ModificarCliente() {
  const navegar = useNavigate();
  const [ventana, setVentana] = useState(null);
  const volver = () => navegar('/gestion-clientes');
  const clientes = useClientes(setVentana, volver);
  const [cedula, setCedula] = useState('');
  const [cliente, setCliente] = useState(null);
  const [datos, setDatos] = useState({ direccion: '', telefono: '', urlSitioWeb: '' });
  const [errores, setErrores] = useState({});
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const cerrar = () => setVentana(null);

  function buscar() {
    const error = reglas.requerido('cédula')(cedula) || reglas.cedula(cedula);
    setErrores(error ? { cedula: error } : {});
    if (error) return;
    const encontrado = (clientes || []).find((c) => c.cedula === cedula.trim());
    if (!encontrado) {
      setCliente(null);
      setVentana({ tipo: 'error', titulo: 'Cliente no encontrado', mensaje: 'No se encontró cliente con esa cédula, ingresa la cédula correcta.',
        botones: [{ texto: 'Cerrar', secundario: true, accion: cerrar }] });
      return;
    }
    setCliente(encontrado);
    setDatos({ direccion: encontrado.direccion, telefono: encontrado.telefono, urlSitioWeb: encontrado.urlSitioWeb });
  }

  async function guardar() {
    const encontrados = validar(datos, {
      direccion: [reglas.requerido('dirección')],
      telefono: [reglas.requerido('teléfono'), reglas.telefono],
      urlSitioWeb: [reglas.requerido('URL del sitio web'), reglas.url],
    });
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'No se pudo modificar', mensaje: 'Se alcanzaron 3 intentos con datos incompletos o inválidos.',
          botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
      }
      return;
    }
    setEnviando(true);
    const r = await api.modificarCliente({ cedula: cliente.cedula, ...datos });
    setEnviando(false);
    if (r.ok) {
      setVentana({ tipo: 'exito', titulo: 'Cliente modificado correctamente', mensaje: 'Los datos del cliente se actualizaron.', botones: [{ texto: 'Cerrar', accion: volver }] });
    } else {
      setVentana({ tipo: 'error', titulo: 'Error al modificar', mensaje: mensajeError(r, 'Ocurrió un error inesperado al modificar, intenta más tarde.'),
        botones: [{ texto: 'Aceptar', secundario: true, accion: cerrar }] });
    }
  }

  return (
    <Modulo>
      <Encabezado miga="Gestión de clientes / Modificar cliente" titulo="Modificar cliente" subtitulo="Busca el cliente por su cédula y actualiza los datos autorizados." />
      <div className="tarjeta" style={{ marginBottom: 20 }}>
        <h2>Buscar cliente</h2>
        <p className="nota">Ingresa la cédula del cliente que solicitó la modificación.</p>
        <div style={{ display: 'flex', gap: 12, alignItems: 'flex-start' }}>
          <div style={{ flex: 1 }}>
            <Campo error={errores.cedula}>
              <input className="entrada" placeholder="1034567890" value={cedula} onChange={(e) => setCedula(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && buscar()} />
            </Campo>
          </div>
          <Boton icono={<Search size={14} />} onClick={buscar} disabled={!clientes}>Buscar cliente</Boton>
        </div>
        {cliente && <div style={{ display: 'flex', gap: 8, alignItems: 'center', color: 'var(--verde)', fontSize: 12.5, marginTop: 12 }}>
          <CircleCheck size={15} /> Cliente encontrado: {cliente.correo}</div>}
      </div>
      {cliente && (
        <div className="tarjeta">
          <h2>Datos del cliente</h2>
          <p className="nota">Solo se pueden modificar los datos autorizados.</p>
          <div className="campos">
            <Campo etiqueta="Correo electrónico"><input className="entrada" readOnly value={cliente.correo} /></Campo>
            <Campo etiqueta="Cédula"><input className="entrada" readOnly value={cliente.cedula} /></Campo>
            <Campo etiqueta="Teléfono" error={errores.telefono}>
              <input className="entrada" value={datos.telefono} onChange={(e) => setDatos({ ...datos, telefono: e.target.value })} />
            </Campo>
            <Campo etiqueta="URL del sitio web" error={errores.urlSitioWeb}>
              <input className="entrada" value={datos.urlSitioWeb} onChange={(e) => setDatos({ ...datos, urlSitioWeb: e.target.value })} />
            </Campo>
            <Campo etiqueta="Dirección" error={errores.direccion} ancho>
              <input className="entrada" value={datos.direccion} onChange={(e) => setDatos({ ...datos, direccion: e.target.value })} />
            </Campo>
          </div>
          <div className="acciones-formulario">
            <Boton secundario icono={null} onClick={volver}>Cancelar</Boton>
            <Boton onClick={guardar} disabled={enviando}>Guardar cambios</Boton>
          </div>
        </div>
      )}
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
