import { Ticket } from 'lucide-react';
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Boton, Campo, CajaInfo, Ventana, reglas, validar, useIntentos } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { mensajeError } from '../../../comun/http.js';
import { Portal, useCliente, COLOR_ESTADO_TICKET, useTicketsCliente } from '../Modulo.jsx';
import { api } from '../api.js';

/** Panel de tickets reportados por el cliente y formulario para reportar un problema nuevo. */
export function ReportarProblema() {
  const navegar = useNavigate();
  const [{ cargando, cliente, error }] = useCliente();
  const { tickets, error: errorTickets, recargar } = useTicketsCliente(cliente);
  const [descripcion, setDescripcion] = useState('');
  const [errores, setErrores] = useState({});
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const alPortal = () => navegar('/cliente');

  async function enviar() {
    const encontrados = validar({ descripcion }, { descripcion: [reglas.requerido('descripción del problema'), reglas.minimo(10)] });
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'No se pudo enviar el reporte', mensaje: 'Se alcanzaron 3 intentos con campos incompletos.',
          botones: [{ texto: 'Regresar', secundario: true, accion: alPortal }] });
      }
      return;
    }
    setEnviando(true);
    const r = await api.reportarProblemaSitioWeb(cliente.idCliente, descripcion);
    setEnviando(false);
    if (r.ok) {
      setDescripcion('');
      intentos.reiniciar();
      recargar();
      setVentana({ tipo: 'exito', titulo: 'Ticket enviado correctamente', mensaje: 'El servicio técnico revisará tu reporte y te contactará.',
        botones: [{ texto: 'Aceptar', accion: () => setVentana(null) }] });
    } else {
      setVentana({ tipo: 'error', titulo: 'Error en la base de datos', mensaje: mensajeError(r, 'No se pudo enviar el ticket, intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: alPortal }] });
    }
  }

  return (
    <Portal>
      <Encabezado miga="Portal / Mis tickets" titulo="Mis tickets" subtitulo="Revisa el estado de tus reportes o cuéntanos qué está fallando en tu sitio web." />
      {cargando ? <div className="tarjeta">Cargando…</div> : error ? <CajaInfo aviso titulo="No se pudieron cargar tus datos">{error}</CajaInfo> : !cliente ? (
        <div className="tarjeta">
          <CajaInfo aviso titulo="Aún no tienes un servicio registrado">
            Para reportar un problema primero debes registrar una <Link to="/cliente/nueva-solicitud"><b style={{ display: 'inline' }}>nueva solicitud</b></Link>.
          </CajaInfo>
        </div>
      ) : (
        <div className="columna">
          <div className="tarjeta">
            <div className="bloque-titulo" style={{ marginBottom: 12 }}><span style={{ display: 'flex', gap: 8, alignItems: 'center' }}><Ticket size={15} /> Tickets reportados</span><span>{tickets?.length ?? 0}</span></div>
            {errorTickets ? (
              <CajaInfo aviso titulo="No se pudieron cargar tus tickets">{errorTickets} <Link to="/cliente"><b style={{ display: 'inline' }}>Regresar a tu página</b></Link></CajaInfo>
            ) : tickets === null ? <div className="lista-vacia">Cargando…</div> : tickets.length === 0 ? <div className="lista-vacia">Aún no has reportado problemas.</div> : (
              <div className="filas-resumen">
                {tickets.map((t) => (
                  <div key={t.idTicket}>
                    <span><b style={{ display: 'inline' }}>{t.titulo}</b> · {t.fechaCreacion}</span>
                    <span><span className={`pill ${COLOR_ESTADO_TICKET[t.estado]}`}>{t.estado.charAt(0) + t.estado.slice(1).toLowerCase()}</span></span>
                  </div>
                ))}
              </div>
            )}
          </div>
          <div className="con-lateral" style={{ gridTemplateColumns: 'minmax(0,1fr) 320px' }}>
            <div className="tarjeta">
              <h2>Reportar un problema nuevo</h2>
              <p className="nota">Entre más detalles nos des, más rápido podremos ayudarte.</p>
              <Campo etiqueta="Descripción detallada del problema" error={errores.descripcion} ayuda="La primera línea se usará como título del ticket">
                <textarea className="entrada" placeholder="Ej. Error al cargar la página de inicio. Desde ayer aparece un error 500…" value={descripcion}
                  onChange={(e) => setDescripcion(e.target.value)} />
              </Campo>
              <div className="acciones-formulario">
                <Boton secundario icono={null} onClick={alPortal}>Cancelar</Boton>
                <Boton onClick={enviar} disabled={enviando}>Enviar reporte</Boton>
              </div>
            </div>
            <div className="tarjeta">
              <h2>Soporte Chibcha</h2>
              <p className="nota">Tu reporte llega al servicio técnico como un ticket con prioridad baja; si es necesario, el técnico lo escala.</p>
              <CajaInfo titulo="Datos de contacto">Se usan los de tu perfil: {cliente.usuario?.correo} · {cliente.telefono}</CajaInfo>
            </div>
          </div>
        </div>
      )}
      {ventana && <Ventana {...ventana} />}
    </Portal>
  );
}
