import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Home, Ticket, ChevronRight, ArrowUpCircle, CircleCheck, Phone, Mail, CalendarDays } from 'lucide-react';
import { EstructuraModulo, Encabezado } from '../estructura.jsx';
import { Boton, CajaInfo, Ventana, useIntentos, ETIQUETA_PRIORIDAD, idCorto } from '../componentes.jsx';
import { api, mensajeError } from '../api.js';

const MENU = [
  { texto: 'Inicio', ruta: '/soporte', Icono: Home, fin: true },
  { texto: 'Gestión de tickets', ruta: '/soporte/tickets', Icono: Ticket },
];
const COLOR_PRIORIDAD = { ALTA: 'roja', MEDIO: 'naranja', BAJA: '' };
const COLOR_ESTADO = { PENDIENTE: 'naranja', COMPLETADO: '', CANCELADA: 'gris' };

function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Servicio Técnico" etiqueta="Servicio técnico" menu={MENU}
      acompana="Revisa los tickets de los clientes, escálalos o márcalos como completados.">
      {children}
    </EstructuraModulo>
  );
}

/** ST-01 Inicializar GUI del técnico de soporte. */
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

/** ST-02 Consultar tickets actuales, ST-04 Escalar ticket y ST-05 Registrar ticket como completado. */
export function GestionTickets() {
  const navegar = useNavigate();
  const volver = () => navegar('/soporte');
  const [tickets, setTickets] = useState(null);
  const [filtro, setFiltro] = useState(null);
  const [aplicado, setAplicado] = useState(null);
  const [orden, setOrden] = useState('recientes');
  const [detalle, setDetalle] = useState(null);
  const [ventana, setVentana] = useState(null);
  const intentos = useIntentos();
  const cerrar = () => setVentana(null);

  async function cargar(idSeleccionado) {
    const r = await api.consultarTickets();
    if (!r.ok) {
      setVentana({ tipo: 'error', titulo: 'No se pudieron consultar los tickets', mensaje: mensajeError(r, 'Intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
      return;
    }
    setTickets(r.datos);
    if (idSeleccionado) verDetalle(idSeleccionado);
  }
  useEffect(() => { cargar(); }, []);

  async function verDetalle(id) {
    const r = await api.consultarDetallesTicket(id);
    if (r.ok) setDetalle(r.datos);
    else setVentana({ tipo: 'error', titulo: 'Error', mensaje: mensajeError(r, 'No se pudo cargar el ticket.'), botones: [{ texto: 'Cerrar', secundario: true, accion: cerrar }] });
  }

  function filtrar() {
    const resultado = (tickets || []).filter((t) => !filtro || t.prioridad === filtro);
    if (resultado.length === 0) {
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'Sin resultados', mensaje: 'Se alcanzaron 3 filtros sin resultados.', botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
      } else {
        setVentana({ tipo: 'error', titulo: 'Sin resultados', mensaje: 'No hay ningún ticket con ese filtro.', botones: [{ texto: 'Continuar', secundario: true, accion: cerrar }] });
      }
      return;
    }
    intentos.reiniciar();
    setAplicado(filtro);
  }

  async function accion(tipo) {
    const r = tipo === 'escalar' ? await api.escalarTicket(detalle.idTicket) : await api.completarTicket(detalle.idTicket);
    const titulo = tipo === 'escalar' ? 'Ticket escalado correctamente' : 'Ticket marcado correctamente';
    if (r.ok) setVentana({ tipo: 'exito', titulo, mensaje: tipo === 'escalar' ? 'El ticket subió al siguiente nivel de prioridad.' : 'El ticket quedó como completado.',
      botones: [{ texto: 'Aceptar', accion: () => { cerrar(); cargar(detalle.idTicket); } }] });
    else setVentana({ tipo: 'error', titulo: 'No se pudo actualizar el ticket', mensaje: mensajeError(r, 'Ocurrió un error en la base de datos.'),
      botones: [{ texto: 'Regresar', secundario: true, accion: () => { cerrar(); cargar(detalle.idTicket); } }] });
  }

  const visibles = (tickets || [])
    .filter((t) => !aplicado || t.prioridad === aplicado)
    .sort((a, b) => (orden === 'recientes' ? 1 : -1) * (new Date(b.fechaCreacion) - new Date(a.fechaCreacion)));
  const pendiente = detalle?.estado === 'PENDIENTE';
  const escalable = pendiente && detalle?.prioridad !== 'ALTA';

  return (
    <Modulo>
      <Encabezado miga="Servicio técnico / Gestión de tickets" titulo="Gestión de tickets" subtitulo="Selecciona un ticket para ver su detalle." />
      <div className="lista-detalle" style={{ gridTemplateColumns: '300px minmax(0,1fr)' }}>
        <div className="tarjeta" style={{ padding: 18 }}>
          <div className="bloque-titulo">Tickets actuales <span>{visibles.length}</span></div>
          <div className="filtros">
            {['BAJA', 'MEDIO', 'ALTA'].map((p) => (
              <button key={p} type="button" className={`filtro${filtro === p ? ' activo' : ''}`} onClick={() => setFiltro(filtro === p ? null : p)}>
                {ETIQUETA_PRIORIDAD[p]}
              </button>
            ))}
          </div>
          <select className="entrada" style={{ height: 32, marginBottom: 10, fontSize: 12 }} value={orden} onChange={(e) => setOrden(e.target.value)}>
            <option value="recientes">Recientes</option>
            <option value="antiguos">Antiguos</option>
          </select>
          <div style={{ display: 'flex', gap: 8, marginBottom: 14 }}>
            <Boton pequeno secundario icono="izquierda" onClick={volver}>Regresar</Boton>
            <Boton pequeno icono={null} onClick={filtrar}>Filtrar</Boton>
          </div>
          {tickets === null ? <div className="lista-vacia">Cargando…</div> : visibles.length === 0 ? <div className="lista-vacia">No hay tickets.</div> :
            visibles.map((t) => (
              <div key={t.idTicket} className={`registro${detalle?.idTicket === t.idTicket ? ' activo' : ''}`} onClick={() => verDetalle(t.idTicket)}>
                <div><b>{t.titulo}</b><small>{idCorto(t.idTicket)} · {ETIQUETA_PRIORIDAD[t.prioridad]}</small></div>
                <span className={`pill ${COLOR_ESTADO[t.estado]}`}>{t.estado === 'COMPLETADO' ? 'Listo' : 'Pend.'}</span>
              </div>
            ))}
        </div>
        <div className="tarjeta">
          {!detalle ? <CajaInfo>Selecciona un ticket de la lista para ver su detalle.</CajaInfo> : (
            <>
              <div className="encabezado-fila" style={{ marginBottom: 6 }}>
                <div>
                  <div className="miga" style={{ marginBottom: 6 }}>{idCorto(detalle.idTicket)}</div>
                  <h2 style={{ fontSize: 20 }}>{detalle.titulo}</h2>
                </div>
                <div style={{ display: 'flex', gap: 6 }}>
                  <span className={`pill ${COLOR_PRIORIDAD[detalle.prioridad]}`}>Prioridad {ETIQUETA_PRIORIDAD[detalle.prioridad].toLowerCase()}</span>
                  <span className={`pill ${COLOR_ESTADO[detalle.estado]}`}>{detalle.estado.charAt(0) + detalle.estado.slice(1).toLowerCase()}</span>
                </div>
              </div>
              <div className="rejilla-3" style={{ margin: '18px 0' }}>
                <div className="dato-pequeno"><Mail size={13} /> Reportado por<b>{detalle.solicitante.correo}</b></div>
                <div className="dato-pequeno"><Phone size={13} /> Teléfono de contacto<b>{detalle.solicitante.telefono}</b></div>
                <div className="dato-pequeno"><CalendarDays size={13} /> Fecha de creación<b>{new Date(detalle.fechaCreacion).toLocaleString('es-CO')}</b></div>
              </div>
              <div className="etiqueta-seccion">Detalles del problema</div>
              <div className="bloque" style={{ whiteSpace: 'pre-wrap', fontSize: 13, lineHeight: 1.6, color: 'var(--texto-suave)' }}>{detalle.descripcion}</div>
              {detalle.observaciones && <><div className="etiqueta-seccion" style={{ marginTop: 16 }}>Observaciones</div><div className="bloque">{detalle.observaciones}</div></>}
              <div className="acciones-formulario">
                <Boton secundario icono={<ArrowUpCircle size={14} />} disabled={!escalable} onClick={() => accion('escalar')}>Escalar ticket</Boton>
                <Boton icono={<CircleCheck size={14} />} disabled={!pendiente} onClick={() => accion('completar')}>Marcar completado</Boton>
              </div>
            </>
          )}
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
