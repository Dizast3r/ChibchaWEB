import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Home, Users, UserPlus, ChevronRight } from 'lucide-react';
import { EstructuraModulo, Encabezado } from '../estructura.jsx';
import { Boton, Campo, CajaInfo, Ventana, reglas, validar, useIntentos } from '../componentes.jsx';
import { api, mensajeError } from '../api.js';

const MENU = [
  { texto: 'Inicio', ruta: '/rrhh', Icono: Home, fin: true },
  { texto: 'Consultar empleados', ruta: '/rrhh/consultar', Icono: Users },
  { texto: 'Crear empleado', ruta: '/rrhh/crear', Icono: UserPlus },
];
const pesos = (n) => new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }).format(n);

function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Gestión de Empleados" etiqueta="Recursos humanos" menu={MENU}
      acompana="Consulta el personal de la empresa y registra nuevos empleados.">
      {children}
    </EstructuraModulo>
  );
}

/** EGST-01 Inicializar GUI del gestor de empleados. */
export function RrhhInicio() {
  return (
    <Modulo>
      <Encabezado miga="Recursos humanos / Inicio" titulo="Gestión de empleados" subtitulo="Selecciona la acción que deseas realizar." />
      <div className="rejilla-2">
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><Users size={17} /></div>
          <h2>Consultar empleados</h2>
          <p>Revisa la información de los empleados registrados en modo solo lectura.</p>
          <Link className="boton" to="/rrhh/consultar">Consultar <ChevronRight size={14} /></Link>
        </div>
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><UserPlus size={17} /></div>
          <h2>Crear empleado</h2>
          <p>Registra un nuevo empleado con su edad, fecha de ingreso, cargo y salario.</p>
          <Link className="boton secundario" to="/rrhh/crear">Crear <ChevronRight size={14} /></Link>
        </div>
      </div>
    </Modulo>
  );
}

/** EGST-02 Consultar datos de empleados. */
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
                <div><b>{e.puesto}</b><small>Ingreso: {e.fechaDeIngreso}</small></div>
              </div>
            ))}
          <div className="pie-lista">Doble clic en un registro para consultar</div>
        </div>
        <div className="tarjeta">
          <h2>Información del empleado</h2>
          <p className="nota">Solo lectura.</p>
          {!visto ? <CajaInfo>Haz doble clic en un empleado de la lista para ver su información.</CajaInfo> : (
            <div className="campos">
              <Campo etiqueta="Rol o cargo en la empresa"><input className="entrada" readOnly value={visto.puesto} /></Campo>
              <Campo etiqueta="Fecha de ingreso"><input className="entrada" readOnly value={visto.fechaDeIngreso} /></Campo>
              <Campo etiqueta="Edad"><input className="entrada" readOnly value={`${visto.edad} años`} /></Campo>
              <Campo etiqueta="Salario"><input className="entrada" readOnly value={pesos(visto.salario)} /></Campo>
              {visto.correo && <Campo etiqueta="Correo electrónico" ancho><input className="entrada" readOnly value={visto.correo} /></Campo>}
            </div>
          )}
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}

/** EGST-03 Crear empleados. */
export function CrearEmpleado() {
  const navegar = useNavigate();
  const volver = () => navegar('/rrhh');
  const [datos, setDatos] = useState({ edad: '', fechaDeIngreso: '', puesto: '', salario: '' });
  const [errores, setErrores] = useState({});
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const cambiar = (campo) => (e) => { setDatos({ ...datos, [campo]: e.target.value }); setErrores((x) => ({ ...x, [campo]: undefined })); };

  async function crear() {
    const encontrados = validar(datos, {
      edad: [reglas.requerido('edad'), (v) => (v && (!/^\d+$/.test(v) || +v < 18 || +v > 100) ? 'La edad debe estar entre 18 y 100 años' : null)],
      fechaDeIngreso: [reglas.requerido('fecha de ingreso'), (v) => (v && !/^\d{2}\/\d{2}\/\d{4}$/.test(v) ? 'Usa el formato dd/mm/aaaa' : null)],
      puesto: [reglas.requerido('rol o cargo')],
      salario: [reglas.requerido('salario'), (v) => (v && !(+v > 0) ? 'El salario debe ser mayor que cero' : null)],
    });
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'No se pudo crear el empleado', mensaje: 'Se alcanzaron 3 intentos con campos vacíos o inválidos.',
          botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
      }
      return;
    }
    setEnviando(true);
    const r = await api.crearEmpleado({ edad: +datos.edad, fechaDeIngreso: datos.fechaDeIngreso, puesto: datos.puesto, salario: +datos.salario });
    setEnviando(false);
    if (r.ok) {
      setVentana({ tipo: 'exito', titulo: 'Empleado creado exitosamente', mensaje: 'El empleado quedó registrado.', botones: [{ texto: 'Continuar', accion: volver }] });
    } else if (r.estado === 400) {
      setErrores({ fechaDeIngreso: 'Revisa la fecha (no puede ser futura) y los demás datos' });
      if (intentos.fallar()) setVentana({ tipo: 'error', titulo: 'No se pudo crear el empleado', mensaje: 'Se alcanzaron 3 intentos con datos inválidos.',
        botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
    } else {
      setVentana({ tipo: 'error', titulo: 'Error en la base de datos', mensaje: mensajeError(r, 'No se pudo crear el empleado, intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
    }
  }

  return (
    <Modulo>
      <Encabezado miga="Recursos humanos / Crear empleado" titulo="Crear empleado" subtitulo="Ingresa los datos del nuevo empleado." />
      <div className="tarjeta">
        <h2>Datos del empleado</h2>
        <p className="nota">Todos los campos son obligatorios.</p>
        <div className="campos">
          <Campo etiqueta="Edad" error={errores.edad}>
            <input className="entrada" inputMode="numeric" placeholder="Ej. 35" value={datos.edad} onChange={cambiar('edad')} />
          </Campo>
          <Campo etiqueta="Fecha de ingreso" error={errores.fechaDeIngreso}>
            <input className="entrada" placeholder="dd/mm/aaaa" value={datos.fechaDeIngreso} onChange={cambiar('fechaDeIngreso')} />
          </Campo>
          <Campo etiqueta="Rol o cargo en la empresa" error={errores.puesto}>
            <input className="entrada" placeholder="Ej. Desarrollador Frontend" value={datos.puesto} onChange={cambiar('puesto')} />
          </Campo>
          <Campo etiqueta="Salario" error={errores.salario}>
            <input className="entrada" inputMode="numeric" placeholder="Ej. 4500000" value={datos.salario} onChange={cambiar('salario')} />
          </Campo>
        </div>
        <div className="acciones-formulario">
          <Boton secundario icono={null} onClick={volver}>Cancelar</Boton>
          <Boton onClick={crear} disabled={enviando}>Crear empleado</Boton>
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
