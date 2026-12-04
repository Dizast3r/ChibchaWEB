import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Boton, Campo, CajaInfo, Ventana, ETIQUETA_PLAN } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { mensajeError } from '../../../comun/http.js';
import { Modulo, useClientes } from '../Modulo.jsx';
import { api } from '../api.js';

/** Lista de clientes; doble clic para ver sus datos y sus solicitudes de hosting. */
export function ConsultarClientes() {
  const navegar = useNavigate();
  const [ventana, setVentana] = useState(null);
  const volver = () => navegar('/gestion-clientes');
  const clientes = useClientes(setVentana, volver);
  const [marcado, setMarcado] = useState(null);
  const [visto, setVisto] = useState(null);
  const [solicitudes, setSolicitudes] = useState(null);

  // Al abrir un cliente se cargan también sus solicitudes de hosting.
  async function ver(cliente) {
    setVisto(cliente);
    setSolicitudes(null);
    const r = await api.consultarSolicitudesCliente(cliente.idCliente);
    if (r.ok) setSolicitudes(r.datos);
    else setVentana({ tipo: 'error', titulo: 'No se pudieron consultar las solicitudes', mensaje: mensajeError(r, 'Intenta más tarde.'),
      botones: [{ texto: 'Cerrar', secundario: true, accion: () => setVentana(null) }] });
  }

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
                onClick={() => setMarcado(c.idCliente)} onDoubleClick={() => ver(c)}>
                <div><b>{c.nombres} {c.apellidos}</b><small>C.C. {c.cedula} · {c.correo}</small></div>
              </div>
            ))}
          <div className="pie-lista">Doble clic en un registro para consultar</div>
        </div>
        <div className="tarjeta">
          <h2>Información del cliente</h2>
          <p className="nota">Solo lectura.</p>
          {!visto ? <CajaInfo>Haz doble clic en un cliente de la lista para ver su información.</CajaInfo> : (
            <>
            <div className="campos">
              <Campo etiqueta="Nombres"><input className="entrada" readOnly value={visto.nombres} /></Campo>
              <Campo etiqueta="Apellidos"><input className="entrada" readOnly value={visto.apellidos} /></Campo>
              <Campo etiqueta="Correo electrónico"><input className="entrada" readOnly value={visto.correo} /></Campo>
              <Campo etiqueta="Cédula"><input className="entrada" readOnly value={visto.cedula} /></Campo>
              <Campo etiqueta="Teléfono"><input className="entrada" readOnly value={visto.telefono} /></Campo>
              <Campo etiqueta="URL del sitio web"><input className="entrada" readOnly value={visto.urlSitioWeb} /></Campo>
              <Campo etiqueta="Dirección" ancho><input className="entrada" readOnly value={visto.direccion} /></Campo>
              <Campo etiqueta="Tarjeta de crédito" ancho>
                <input className="entrada" readOnly value={visto.tarjeta ? `${visto.tarjeta.franquicia} ${visto.tarjeta.numeroTarjeta} · vence ${visto.tarjeta.fechaExpiracion}` : 'Sin tarjeta'} />
              </Campo>
            </div>
            <div className="etiqueta-seccion" style={{ marginTop: 18 }}>Solicitudes de hosting</div>
            {solicitudes === null ? <div className="lista-vacia">Cargando…</div> : solicitudes.length === 0 ? <div className="lista-vacia">El cliente no tiene solicitudes.</div> : (
              <div className="filas-resumen">
                {solicitudes.map((s) => (
                  <div key={s.idSolicitudCliente}>
                    <span>{s.paqueteHosting?.nombre} · {ETIQUETA_PLAN[s.planDePago] || s.planDePago}</span>
                    <span><span className={`pill ${s.estado === 'PENDIENTE' ? 'naranja' : s.estado === 'RECHAZADA' ? 'roja' : ''}`}>{s.estado.charAt(0) + s.estado.slice(1).toLowerCase()}</span></span>
                  </div>
                ))}
              </div>
            )}
            </>
          )}
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
