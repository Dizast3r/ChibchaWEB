import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff } from 'lucide-react';
import { EstructuraPublica } from '../estructura.jsx';
import { Boton, Campo, Ventana, reglas, validar, useIntentos } from '../componentes.jsx';
import { api, mensajeError } from '../api.js';
import PanelAcceso from './PanelAcceso.jsx';

const DEFINICION = {
  nombres: [reglas.requerido('nombres')],
  apellidos: [reglas.requerido('apellidos')],
  correo: [reglas.requerido('correo electrónico'), reglas.correo],
  contraseña: [reglas.requerido('contraseña'), reglas.minimo(8)],
};

/** AUTH-02 Registrar usuario de cliente en el sistema (rol = CLIENTE). */
export default function Registro() {
  const navegar = useNavigate();
  const [datos, setDatos] = useState({ nombres: '', apellidos: '', correo: '', contraseña: '' });
  const [errores, setErrores] = useState({});
  const [ver, setVer] = useState(false);
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const cambiar = (campo) => (e) => { setDatos({ ...datos, [campo]: e.target.value }); setErrores((x) => ({ ...x, [campo]: undefined })); };

  async function registrarse() {
    const encontrados = validar(datos, DEFINICION);
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'No se pudo completar el registro', mensaje: 'Se alcanzaron 3 intentos con campos incompletos o con errores.',
          botones: [{ texto: 'Regresar', secundario: true, accion: () => navegar('/') }] });
      }
      return;
    }
    setEnviando(true);
    const r = await api.registrarUsuarioCliente(datos);
    setEnviando(false);
    if (r.ok) {
      setVentana({ tipo: 'exito', titulo: 'Usuario registrado', mensaje: 'Tu cuenta de cliente fue creada. Ahora puedes iniciar sesión.',
        botones: [{ texto: 'Aceptar', accion: () => navegar('/iniciar-sesion') }] });
    } else if (r.estado === 409 || r.estado === 400) {
      setErrores({ correo: r.estado === 409 ? 'Ya existe un usuario registrado con ese correo' : undefined });
      if (r.estado === 400) setErrores({ contraseña: mensajeError(r, 'Revisa los datos ingresados') });
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'No se pudo completar el registro', mensaje: 'Se alcanzaron 3 intentos con datos con errores.',
          botones: [{ texto: 'Regresar', secundario: true, accion: () => navegar('/') }] });
      }
    } else {
      setVentana({ tipo: 'error', titulo: 'Error en la base de datos', mensaje: mensajeError(r, 'No se pudo registrar el usuario, intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: () => navegar('/') }] });
    }
  }

  return (
    <EstructuraPublica>
      <div className="acceso">
        <PanelAcceso titulo={<>Te damos la<br />bienvenida.</>} texto="Crea tu cuenta y comienza a administrar tus proyectos en Chibcha Web." />
        <form className="tarjeta formulario-acceso" onSubmit={(e) => { e.preventDefault(); registrarse(); }} noValidate>
          <h2>Crear tu cuenta</h2>
          <p className="nota">Ingresa tus datos para registrarte en Chibcha Web.</p>
          <div className="etiqueta-seccion">Información personal</div>
          <div className="campos">
            <Campo etiqueta="Nombres" error={errores.nombres}>
              <input className="entrada" placeholder="Ej. Juan Alberto" value={datos.nombres} onChange={cambiar('nombres')} />
            </Campo>
            <Campo etiqueta="Apellidos" error={errores.apellidos}>
              <input className="entrada" placeholder="Ej. Pérez Gómez" value={datos.apellidos} onChange={cambiar('apellidos')} />
            </Campo>
            <Campo etiqueta="Correo electrónico" error={errores.correo} ancho>
              <input className="entrada" type="email" placeholder="juan.perez@ejemplo.com" value={datos.correo} onChange={cambiar('correo')} />
            </Campo>
          </div>
          <hr className="separador" />
          <Campo etiqueta="Contraseña" error={errores.contraseña} ayuda="Mínimo 8 caracteres">
            <div className="con-icono">
              <input className="entrada" type={ver ? 'text' : 'password'} placeholder="••••••••" value={datos.contraseña} onChange={cambiar('contraseña')} />
              <button type="button" onClick={() => setVer(!ver)} aria-label="Mostrar contraseña">{ver ? <EyeOff size={15} /> : <Eye size={15} />}</button>
            </div>
          </Campo>
          <div style={{ textAlign: 'center', marginTop: 22 }}>
            <Boton type="submit" disabled={enviando}>Registrarse</Boton>
          </div>
          <div className="pie-formulario">¿Ya tienes una cuenta? <Link to="/iniciar-sesion">Inicia sesión</Link></div>
        </form>
      </div>
      {ventana && <Ventana {...ventana} />}
    </EstructuraPublica>
  );
}
