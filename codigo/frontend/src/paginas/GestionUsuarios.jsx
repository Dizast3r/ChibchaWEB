import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Home, UserPlus, Users, ChevronRight, Eye, EyeOff } from 'lucide-react';
import { EstructuraModulo, Encabezado } from '../estructura.jsx';
import { Boton, Campo, Ventana, reglas, validar, useIntentos } from '../componentes.jsx';
import { api, mensajeError } from '../api.js';

const MENU = [
  { texto: 'Inicio', ruta: '/usuarios', Icono: Home, fin: true },
  { texto: 'Crear usuario', ruta: '/usuarios/crear', Icono: UserPlus },
  { texto: 'Consultar usuarios', Icono: Users, deshabilitado: true },
];
// Roles que puede tomar un empleado (jerarquía de actores); se cargan en la base de datos inicial
const ROLES = ['Técnico', 'Gestor de clientes', 'Gestor de empleados', 'Administrador'];

function Modulo({ children }) {
  return (
    <EstructuraModulo modulo="Gestión de Usuarios" etiqueta="Gestión de usuarios" menu={MENU}
      acompana="Crea las cuentas de usuario de los empleados con el rol que les corresponde.">
      {children}
    </EstructuraModulo>
  );
}

/** UGST-01 Inicializar GUI del administrador de usuarios. */
export function UsuariosInicio() {
  return (
    <Modulo>
      <Encabezado miga="Gestión de usuarios / Inicio" titulo="Gestión de usuarios" subtitulo="Selecciona la acción que deseas realizar." />
      <div className="rejilla-2">
        <div className="tarjeta tarjeta-accion">
          <div className="icono"><UserPlus size={17} /></div>
          <h2>Crear usuario</h2>
          <p>Registra una cuenta nueva y asígnale el rol del empleado.</p>
          <Link className="boton" to="/usuarios/crear">Crear <ChevronRight size={14} /></Link>
        </div>
        <div className="tarjeta tarjeta-accion" style={{ opacity: 0.55 }}>
          <div className="icono"><Users size={17} /></div>
          <h2>Consultar usuarios</h2>
          <p>Caso de uso no incluido en esta entrega.</p>
          <button className="boton secundario" disabled>No disponible</button>
        </div>
      </div>
    </Modulo>
  );
}

/** UGST-02 Crear usuarios. */
export function CrearUsuario() {
  const navegar = useNavigate();
  const volver = () => navegar('/usuarios');
  const [datos, setDatos] = useState({ nombres: '', apellidos: '', correo: '', contraseña: '', rol: '' });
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
      nombres: [reglas.requerido('nombres')],
      apellidos: [reglas.requerido('apellidos')],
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
      setVentana({ tipo: 'exito', titulo: 'Usuario creado', mensaje: `La cuenta ${r.datos.correo} quedó registrada con el rol ${r.datos.rol.nombre}.`,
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
          <Campo etiqueta="Nombres" error={errores.nombres}>
            <input className="entrada" placeholder="Ej. Ana María" value={datos.nombres} onChange={cambiar('nombres')} />
          </Campo>
          <Campo etiqueta="Apellidos" error={errores.apellidos}>
            <input className="entrada" placeholder="Ej. Ruiz Torres" value={datos.apellidos} onChange={cambiar('apellidos')} />
          </Campo>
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
