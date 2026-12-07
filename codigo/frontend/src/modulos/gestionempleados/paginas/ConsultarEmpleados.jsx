import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Boton, Campo, CajaInfo, Ventana } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { pesos, Modulo } from '../Modulo.jsx';
import { api } from '../api.js';

/** Lista de empleados; doble clic para ver el detalle. */
export function ConsultarEmpleados() {
  const navegar = useNavigate();
  const volver = () => navegar('/rrhh');
  const [empleados, setEmpleados] = useState(null);
  const [marcado, setMarcado] = useState(null);
  const [visto, setVisto] = useState(null);
  const [ventana, setVentana] = useState(null);
  useEffect(() => {
    api.consultarEmpleados().then((r) => {
      if (r.ok) setEmpleados(r.datos);
      else setVentana({ tipo: 'error', titulo: 'No se pudo consultar', mensaje: 'No se pudieron consultar los empleados, intenta más tarde.',
        botones: [{ texto: 'Cerrar', secundario: true, accion: volver }] });
    });
  }, []);

  return (
    <Modulo>
      <Encabezado miga="Recursos humanos / Consultar empleados" titulo="Consultar empleados" subtitulo="Selecciona un empleado y haz doble clic para ver su información."
        derecha={<Boton secundario icono="izquierda" onClick={volver}>Regresar</Boton>} />
      <div className="lista-detalle">
        <div className="tarjeta" style={{ padding: 18 }}>
          <div className="bloque-titulo" style={{ marginBottom: 14 }}>Empleados registrados <span>{empleados?.length ?? 0}</span></div>
          {empleados === null ? <div className="lista-vacia">Cargando…</div> : empleados.length === 0 ? <div className="lista-vacia">No hay empleados registrados.</div> :
            empleados.map((e) => (
              <div key={e.idEmpleado} className={`registro${marcado === e.idEmpleado ? ' activo' : ''}`}
                onClick={() => setMarcado(e.idEmpleado)} onDoubleClick={() => setVisto(e)}>
                <div><b>{`${e.nombres} ${e.apellidos}`.trim()}</b><small>{e.puesto} · Ingreso: {e.fechaDeIngreso}</small></div>
              </div>
            ))}
          <div className="pie-lista">Doble clic en un registro para consultar</div>
        </div>
        <div className="tarjeta">
          <h2>Información del empleado</h2>
          <p className="nota">Solo lectura.</p>
          {!visto ? <CajaInfo>Haz doble clic en un empleado de la lista para ver su información.</CajaInfo> : (
            <div className="campos">
              <Campo etiqueta="Nombres"><input className="entrada" readOnly value={visto.nombres} /></Campo>
              <Campo etiqueta="Apellidos"><input className="entrada" readOnly value={visto.apellidos} /></Campo>
              <Campo etiqueta="Rol o cargo en la empresa"><input className="entrada" readOnly value={visto.puesto} /></Campo>
              <Campo etiqueta="Fecha de ingreso"><input className="entrada" readOnly value={visto.fechaDeIngreso} /></Campo>
              <Campo etiqueta="Edad"><input className="entrada" readOnly value={`${visto.edad} años`} /></Campo>
              <Campo etiqueta="Salario"><input className="entrada" readOnly value={pesos(visto.salario)} /></Campo>
              {visto.usuario?.correo && <Campo etiqueta="Correo electrónico" ancho><input className="entrada" readOnly value={visto.usuario.correo} /></Campo>}
            </div>
          )}
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
