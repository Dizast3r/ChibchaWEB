import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, Mail } from 'lucide-react';
import { EstructuraPublica } from '../../../comun/estructura.jsx';
import { Boton, Campo, Ventana, reglas, validar, useIntentos } from '../../../comun/componentes.jsx';
import { mensajeError } from '../../../comun/http.js';
import { api } from '../api.js';
import { useSesion, rutaSegunRol } from '../../../comun/sesion.jsx';
import PanelAcceso from '../componentes/PanelAcceso.jsx';

const DEFINICION = {
  correo: [reglas.requerido('correo electrónico'), reglas.correo],
  contraseña: [reglas.requerido('contraseña')],
};

/** Inicio de sesión. Tras 3 intentos fallidos el servidor bloquea el acceso durante 15 minutos. */
export default function IniciarSesion() {
  const navegar = useNavigate();
  const { iniciar } = useSesion();
  const [datos, setDatos] = useState({ correo: '', contraseña: '' });
  const [errores, setErrores] = useState({});
  const [aviso, setAviso] = useState('');
  const [ver, setVer] = useState(false);
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const intentosCampos = useIntentos();
  const volverInicio = [{ texto: 'Regresar', secundario: true, accion: () => navegar('/') }];

  async function ingresar() {
    const encontrados = validar(datos, DEFINICION);
    setErrores(encontrados);
    setAviso('');
    if (Object.keys(encontrados).length) {
      if (intentosCampos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'Error al completar los datos', mensaje: 'Se alcanzaron 3 intentos sin completar los datos de inicio de sesión.', botones: volverInicio });
      }
      return;
    }
    setEnviando(true);
    const r = await api.iniciarSesion(datos.correo, datos.contraseña);
    setEnviando(false);
    if (r.ok) {
      setVentana({ tipo: 'exito', titulo: 'Sesión iniciada', mensaje: `Bienvenido, ${r.datos.correo}. Ingresarás como ${r.datos.rol.nombre}.`,
        botones: [{ texto: 'Continuar', accion: () => { iniciar(r.datos); navegar(rutaSegunRol(r.datos)); } }] });
    } else if (r.estado === 401) {
      setAviso(`Credenciales incorrectas. Te quedan ${r.datos?.intentosRestantes ?? 0} intento(s).`);
    } else if (r.estado === 423) {
      setVentana({ tipo: 'error', titulo: 'Error al iniciar sesión', mensaje: mensajeError(r, 'El acceso quedó bloqueado.'), botones: volverInicio });
    } else if (r.estado === 400) {
      setErrores({ correo: mensajeError(r, 'Revisa los datos') });
    } else {
      setVentana({ tipo: 'error', titulo: 'Error', mensaje: mensajeError(r, 'Ocurrió un error, intenta más tarde.'), botones: volverInicio });
    }
  }

  return (
    <EstructuraPublica>
      <div className="acceso">
        <PanelAcceso titulo={<>Tu hosting,<br />en un solo lugar.</>} texto="Inicia sesión y empieza a explorar. Accede a tus solicitudes y al soporte de tu sitio web." />
        <div>
          <form className="tarjeta formulario-acceso" onSubmit={(e) => { e.preventDefault(); ingresar(); }} noValidate>
            <h2>Iniciar sesión</h2>
            <p className="nota">Ingresa tu correo y contraseña para acceder a tu portal.</p>
            <div className="columna">
              <Campo etiqueta="Correo electrónico" error={errores.correo}>
                <div className="con-icono">
                  <input className="entrada" type="email" placeholder="juan.perez@ejemplo.com" value={datos.correo}
                    onChange={(e) => setDatos({ ...datos, correo: e.target.value })} />
                  <Mail size={15} />
                </div>
              </Campo>
              <Campo etiqueta="Contraseña" error={errores.contraseña}>
                <div className="con-icono">
                  <input className="entrada" type={ver ? 'text' : 'password'} placeholder="••••••••" value={datos.contraseña}
                    onChange={(e) => setDatos({ ...datos, contraseña: e.target.value })} />
                  <button type="button" onClick={() => setVer(!ver)} aria-label="Mostrar contraseña">{ver ? <EyeOff size={15} /> : <Eye size={15} />}</button>
                </div>
              </Campo>
            </div>
            {aviso && <div className="alerta-formulario">{aviso}</div>}
            <div style={{ marginTop: 22 }}>
              <Boton type="submit" disabled={enviando}>Ingresar</Boton>
            </div>
            <hr className="separador" />
            <div className="pie-formulario" style={{ textAlign: 'left', marginTop: 0 }}>¿Aún no tienes cuenta? <Link to="/registro">Regístrate en Chibcha Web</Link></div>
          </form>
          <div className="pie-formulario" style={{ textAlign: 'left', fontSize: 11 }}>Vuelve al <Link to="/">inicio</Link> para conocer la empresa y los paquetes disponibles.</div>
        </div>
      </div>
      {ventana && <Ventana {...ventana} />}
    </EstructuraPublica>
  );
}
