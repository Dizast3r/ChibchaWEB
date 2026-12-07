import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Boton, Campo, Ventana, reglas, validar, useIntentos } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { mensajeError } from '../../../comun/http.js';
import { Modulo } from '../Modulo.jsx';
import { api } from '../api.js';

/** Formulario para registrar un empleado. */
export function CrearEmpleado() {
  const navegar = useNavigate();
  const volver = () => navegar('/rrhh');
  const [datos, setDatos] = useState({ nombres: '', apellidos: '', edad: '', fechaDeIngreso: '', puesto: '', salario: '' });
  const [errores, setErrores] = useState({});
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const cambiar = (campo) => (e) => { setDatos({ ...datos, [campo]: e.target.value }); setErrores((x) => ({ ...x, [campo]: undefined })); };

  async function crear() {
    const encontrados = validar(datos, {
      nombres: [reglas.requerido('nombres')],
      apellidos: [reglas.requerido('apellidos')],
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
    const r = await api.crearEmpleado({ nombres: datos.nombres, apellidos: datos.apellidos, edad: +datos.edad, fechaDeIngreso: datos.fechaDeIngreso, puesto: datos.puesto, salario: +datos.salario });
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
          <Campo etiqueta="Nombres" error={errores.nombres}>
            <input className="entrada" placeholder="Ej. Laura Marcela" value={datos.nombres} onChange={cambiar('nombres')} />
          </Campo>
          <Campo etiqueta="Apellidos" error={errores.apellidos}>
            <input className="entrada" placeholder="Ej. Gómez Rojas" value={datos.apellidos} onChange={cambiar('apellidos')} />
          </Campo>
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
