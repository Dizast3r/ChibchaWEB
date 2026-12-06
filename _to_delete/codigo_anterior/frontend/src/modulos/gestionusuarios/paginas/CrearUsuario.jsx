import { Eye, EyeOff } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Boton, Campo, Ventana, reglas, validar, useIntentos } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { mensajeError } from '../../../comun/http.js';
import { ROLES, Modulo } from '../Modulo.jsx';
import { api } from '../api.js';

/** Formulario para crear la cuenta de un empleado con su rol. */
export function CrearUsuario() {
  const navegar = useNavigate();
  const volver = () => navegar('/usuarios');
  const [datos, setDatos] = useState({ correo: '', contraseña: '', rol: '' });
  const [errores, setErrores] = useState({});
  const [ver, setVer] = useState(false);
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const cambiar = (campo) => (e) => { setDatos({ ...datos, [campo]: e.target.value }); setErrores((x) => ({ ...x, [campo]: undefined })); };
  const tresIntentos = () => setVentana({ tipo: 'error', titulo: 'No se pudo crear el usuario', mensaje: 'Se alcanzaron 3 intentos con campos incompletos o inválidos.',
    botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });

  async function crear() {
    const encontrados = validar(datos, {
      correo: [reglas.requerido('correo electrónico'), reglas.correo],
      contraseña: [reglas.requerido('contraseña'), reglas.minimo(8)],
      rol: [reglas.requerido('rol')],
    });
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) tresIntentos();
      return;
    }
    setEnviando(true);
    const r = await api.crearUsuario(datos);
    setEnviando(false);
    if (r.ok) {
      setVentana({ tipo: 'exito', titulo: 'Usuario creado', mensaje: `La cuenta ${datos.correo.trim().toLowerCase()} quedó registrada con el rol ${datos.rol}.`,
        botones: [{ texto: 'Aceptar', accion: volver }] });
    } else if (r.estado === 409 || r.estado === 400) {
      setErrores({ correo: mensajeError(r, 'Revisa los datos') });
      if (intentos.fallar()) tresIntentos();
    } else {
      setVentana({ tipo: 'error', titulo: 'Error en la base de datos', mensaje: mensajeError(r, 'No se pudo crear el usuario, intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
    }
  }

  return (
    <Modulo>
      <Encabezado miga="Gestión de usuarios / Crear usuario" titulo="Crear usuario" subtitulo="Ingresa los datos de la cuenta y el rol del empleado." />
      <div className="tarjeta">
        <h2>Datos del usuario</h2>
        <p className="nota">Todos los campos son obligatorios.</p>
        <div className="campos">
          <Campo etiqueta="Correo electrónico" error={errores.correo}>
            <input className="entrada" placeholder="ana.ruiz@chibchaweb.co" value={datos.correo} onChange={cambiar('correo')} />
          </Campo>
          <Campo etiqueta="Rol" error={errores.rol}>
            <select className="entrada" value={datos.rol} onChange={cambiar('rol')}>
              <option value="">Selecciona un rol</option>
              {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
            </select>
          </Campo>
          <Campo etiqueta="Contraseña" error={errores.contraseña} ayuda="Mínimo 8 caracteres">
            <div className="con-icono">
              <input className="entrada" type={ver ? 'text' : 'password'} placeholder="••••••••" value={datos.contraseña} onChange={cambiar('contraseña')} />
              <button type="button" onClick={() => setVer(!ver)} aria-label="Mostrar contraseña">{ver ? <EyeOff size={15} /> : <Eye size={15} />}</button>
            </div>
          </Campo>
        </div>
        <div className="acciones-formulario">
          <Boton secundario icono={null} onClick={volver}>Cancelar</Boton>
          <Boton onClick={crear} disabled={enviando}>Crear usuario</Boton>
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
