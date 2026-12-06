import { Globe, CreditCard } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Boton, Campo, CajaInfo, Ventana, Pasos, Opciones, reglas, validar, useIntentos, ETIQUETA_PLAN } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { mensajeError } from '../../../comun/http.js';
import { useSesion } from '../../../comun/sesion.jsx';
import { PAQUETES, PLANES, Portal, useCliente } from '../Modulo.jsx';
import { api } from '../api.js';

/**
 * Asistente de tres pasos: solicitud de hosting (crea el perfil del cliente si aún no existe), datos del
 * propietario del dominio y envío del dominio a validación.
 */
export function NuevaSolicitud() {
  const navegar = useNavigate();
  const { usuario } = useSesion();
  const [{ cargando, cliente, error }, setCliente] = useCliente();
  const [paso, setPaso] = useState(1);
  const [ventana, setVentana] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const [solicitud, setSolicitud] = useState({ paqueteHosting: '', planDePago: '', registrarDominio: true,
    urlSitioWeb: '', cedula: '', nombres: '', apellidos: '', direccion: '', telefono: '', numeroTarjeta: '', fechaExpiracion: '', codigoSeguridad: '' });
  const [propietario, setPropietario] = useState({ nombreCompleto: '', correo: usuario?.correo || '', telefono: '', nombreDominio: '' });
  const [errores, setErrores] = useState({});
  const intentos = useIntentos();
  const cerrar = () => setVentana(null);
  const alPortal = () => navegar('/cliente');
  const s = (campo) => (e) => { setSolicitud({ ...solicitud, [campo]: e.target.value }); setErrores((x) => ({ ...x, [campo]: undefined })); };
  // Si el cliente ya tiene perfil, su nombre se propone como propietario del dominio.
  useEffect(() => {
    if (cliente && !propietario.nombreCompleto) setPropietario((x) => ({ ...x, nombreCompleto: `${cliente.nombres} ${cliente.apellidos}`.trim() }));
  }, [cliente]);
  const p = (campo) => (e) => { setPropietario({ ...propietario, [campo]: e.target.value }); setErrores((x) => ({ ...x, [campo]: undefined })); };

  function demasiadosIntentos(titulo) {
    setVentana({ tipo: 'error', titulo, mensaje: 'Se alcanzaron 3 intentos con campos incompletos o con errores.',
      botones: [{ texto: 'Regresar', secundario: true, accion: alPortal }] });
  }

  // ---- Paso 1: perfil del cliente y solicitud de hosting ----
  async function enviarSolicitud() {
    const definicion = { paqueteHosting: [reglas.requerido('paquete de hosting')], planDePago: [reglas.requerido('periodicidad de pago')] };
    if (!cliente) {
      Object.assign(definicion, {
        urlSitioWeb: [reglas.requerido('dirección del sitio web'), reglas.url],
        cedula: [reglas.requerido('cédula'), reglas.cedula],
        nombres: [reglas.requerido('nombres')],
        apellidos: [reglas.requerido('apellidos')],
        direccion: [reglas.requerido('dirección')],
        telefono: [reglas.requerido('teléfono'), reglas.telefono],
        numeroTarjeta: [reglas.requerido('número de tarjeta'), (v) => (v && !/^[\d\s-]{13,23}$/.test(v) ? 'Número de tarjeta no válido' : null)],
        fechaExpiracion: [reglas.requerido('fecha de expiración'), (v) => (v && !/^(0[1-9]|1[0-2])\/\d{2}$/.test(v) ? 'Usa el formato MM/AA' : null)],
        codigoSeguridad: [reglas.requerido('CVV'), (v) => (v && !/^\d{3,4}$/.test(v) ? 'CVV de 3 o 4 dígitos' : null)],
      });
    }
    const encontrados = validar(solicitud, definicion);
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) demasiadosIntentos('No se pudo registrar la solicitud');
      return;
    }
    setEnviando(true);
    let perfil = cliente;
    if (!perfil) {
      const r = await api.crearCliente({ cedula: solicitud.cedula, nombres: solicitud.nombres, apellidos: solicitud.apellidos, direccion: solicitud.direccion, telefono: solicitud.telefono,
        urlSitioWeb: solicitud.urlSitioWeb, idUsuario: usuario.idUsuario,
        tarjeta: { numeroTarjeta: solicitud.numeroTarjeta, fechaExpiracion: solicitud.fechaExpiracion, codigoSeguridad: solicitud.codigoSeguridad } });
      if (!r.ok) {
        setEnviando(false);
        if (r.estado === 400 || r.estado === 409) {
          const m = mensajeError(r, 'Revisa los datos');
          setErrores(/tarjeta/i.test(m) ? { numeroTarjeta: m } : /cédula/i.test(m) ? { cedula: m } : { urlSitioWeb: m });
          if (intentos.fallar()) demasiadosIntentos('No se pudo registrar la solicitud');
        } else {
          setVentana({ tipo: 'error', titulo: 'Error en la base de datos', mensaje: mensajeError(r, 'Intenta más tarde.'), botones: [{ texto: 'Regresar', secundario: true, accion: alPortal }] });
        }
        return;
      }
      perfil = r.datos;
      setCliente(perfil);
    }
    const r = await api.crearSolicitudCliente({ idCliente: perfil.idCliente, paqueteHosting: solicitud.paqueteHosting, planDePago: solicitud.planDePago });
    setEnviando(false);
    if (!r.ok) {
      setVentana({ tipo: 'error', titulo: 'Error en la base de datos', mensaje: mensajeError(r, 'No se pudo registrar la solicitud, intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: alPortal }] });
      return;
    }
    intentos.reiniciar();
    const ofrecerDominio = () => setVentana({ tipo: 'exito', titulo: 'Solicitudes de dominio',
      mensaje: 'Si deseas, también podemos colaborarte con las solicitudes de dominio.',
      botones: [{ texto: 'Cerrar', secundario: true, accion: alPortal }, { texto: 'Registrar dominio', accion: () => { cerrar(); setPaso(2); } }] });
    setVentana({ tipo: 'exito', titulo: 'Solicitud registrada exitosamente', mensaje: 'Se te informará cuando sea aprobada.',
      botones: [{ texto: 'Continuar', accion: () => { if (solicitud.registrarDominio) { cerrar(); setPaso(2); } else ofrecerDominio(); } }] });
  }

  // ---- Paso 2: datos del propietario del dominio ----
  function crearSolicitudRegistro() {
    const encontrados = validar(propietario, {
      nombreCompleto: [reglas.requerido('nombre completo')],
      correo: [reglas.requerido('correo electrónico'), reglas.correo],
      telefono: [reglas.requerido('teléfono'), reglas.telefono],
      nombreDominio: [reglas.requerido('dominio'), reglas.dominio],
    });
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) demasiadosIntentos('No se pudo registrar el dominio');
      return;
    }
    setPaso(3);
  }

  // ---- Paso 3: validación del dominio ----
  async function enviarValidacion() {
    setVentana({ tipo: 'espera', titulo: 'Validando tu dominio', mensaje: 'Tu solicitud ha sido enviada para validar, por favor espera.', botones: [] });
    const r = await api.solicitarRegistroDominio(propietario);
    if (r.ok && r.datos.aprobada) {
      setVentana({ tipo: 'exito', titulo: 'Dominio aprobado', mensaje: 'Solicitud de dominio procesada correctamente.', botones: [{ texto: 'Aceptar', accion: alPortal }] });
    } else if (r.ok) {
      setVentana({ tipo: 'error', titulo: 'Validación rechazada', mensaje: 'Tu validación de dominio ha sido rechazada, por favor revisa tus datos o actualízalos.',
        botones: [{ texto: 'Regresar', secundario: true, accion: () => { cerrar(); setPaso(2); } }] });
    } else {
      setVentana({ tipo: 'error', titulo: 'No se pudo procesar el dominio', mensaje: mensajeError(r, 'Ocurrió un error, intenta más tarde.'),
        botones: [{ texto: 'Regresar', secundario: true, accion: () => { cerrar(); setPaso(2); } }] });
    }
  }

  return (
    <Portal>
      <Encabezado miga="Portal / Nueva solicitud" titulo="Nueva solicitud de hosting y dominio"
        subtitulo="Completa los pasos para solicitar tu paquete y el registro de tu dominio." />
      <Pasos actual={paso} />
      {cargando ? <div className="tarjeta">Cargando…</div> : error ? <CajaInfo aviso titulo="No se pudieron cargar tus datos">{error}</CajaInfo> : (
        <>
          {paso === 1 && (
            <div className="con-lateral" style={{ gridTemplateColumns: 'minmax(0,1fr) 320px' }}>
              <div className="tarjeta">
                <h2>Tu paquete y dominio</h2>
                <p className="nota">Selecciona el paquete de hosting y la acción que deseas realizar con tu dominio.</p>
                <div className="columna" style={{ marginBottom: 18 }}>
                  <Campo etiqueta="Paquete de hosting" error={errores.paqueteHosting}>
                    <Opciones valores={PAQUETES} valor={solicitud.paqueteHosting} error={errores.paqueteHosting}
                      alCambiar={(v) => { setSolicitud({ ...solicitud, paqueteHosting: v }); setErrores((x) => ({ ...x, paqueteHosting: undefined })); }} />
                  </Campo>
                  <Campo etiqueta="Acción de dominio">
                    <Opciones valores={['Registrar dominio']} columnas={3} valor={solicitud.registrarDominio ? 'Registrar dominio' : ''}
                      alCambiar={() => setSolicitud({ ...solicitud, registrarDominio: !solicitud.registrarDominio })} />
                  </Campo>
                </div>
                {cliente ? (
                  <div className="campos">
                    <Campo etiqueta="Dirección del sitio web"><input className="entrada" readOnly value={cliente.urlSitioWeb} /></Campo>
                    <Campo etiqueta="Tarjeta registrada"><input className="entrada" readOnly value={`${cliente.tarjeta?.franquicia ?? ''} ${cliente.tarjeta?.numeroTarjeta ?? ''} · vence ${cliente.tarjeta?.fechaExpiracion ?? ''}`} /></Campo>
                  </div>
                ) : (
                  <>
                    <div className="campos">
                      <Campo etiqueta="Dirección del sitio web" error={errores.urlSitioWeb} ancho>
                        <input className="entrada" placeholder="chibchamarket.com" value={solicitud.urlSitioWeb} onChange={s('urlSitioWeb')} />
                      </Campo>
                      <Campo etiqueta="Nombres" error={errores.nombres}>
                        <input className="entrada" placeholder="Jorge Miguel" value={solicitud.nombres} onChange={s('nombres')} />
                      </Campo>
                      <Campo etiqueta="Apellidos" error={errores.apellidos}>
                        <input className="entrada" placeholder="Méndez Barón" value={solicitud.apellidos} onChange={s('apellidos')} />
                      </Campo>
                      <Campo etiqueta="Cédula" error={errores.cedula}>
                        <input className="entrada" placeholder="1034567890" value={solicitud.cedula} onChange={s('cedula')} />
                      </Campo>
                      <Campo etiqueta="Teléfono" error={errores.telefono}>
                        <input className="entrada" placeholder="+57 312 456 7890" value={solicitud.telefono} onChange={s('telefono')} />
                      </Campo>
                      <Campo etiqueta="Dirección" error={errores.direccion} ancho>
                        <input className="entrada" placeholder="Carrera 40 #18-20 Norte, Bogotá" value={solicitud.direccion} onChange={s('direccion')} />
                      </Campo>
                    </div>
                    <hr className="separador" />
                    <div className="etiqueta-seccion" style={{ display: 'flex', gap: 8, alignItems: 'center' }}><CreditCard size={14} /> Información de pago</div>
                    <div className="campos" style={{ gridTemplateColumns: '2fr 1fr 1fr' }}>
                      <Campo etiqueta="Número de tarjeta" error={errores.numeroTarjeta} ayuda="Visa, MasterCard o Diners">
                        <input className="entrada" inputMode="numeric" placeholder="4111 1111 1111 1111" value={solicitud.numeroTarjeta} onChange={s('numeroTarjeta')} />
                      </Campo>
                      <Campo etiqueta="Vencimiento" error={errores.fechaExpiracion}>
                        <input className="entrada" placeholder="MM/AA" value={solicitud.fechaExpiracion} onChange={s('fechaExpiracion')} />
                      </Campo>
                      <Campo etiqueta="CVV" error={errores.codigoSeguridad}>
                        <input className="entrada" inputMode="numeric" placeholder="123" value={solicitud.codigoSeguridad} onChange={s('codigoSeguridad')} />
                      </Campo>
                    </div>
                  </>
                )}
                <div className="acciones-formulario">
                  <Boton secundario icono={null} onClick={alPortal}>Cancelar</Boton>
                  <Boton onClick={enviarSolicitud} disabled={enviando}>Continuar</Boton>
                </div>
              </div>
              <div className="columna">
                <div className="tarjeta">
                  <h2>Periodicidad de pago</h2>
                  <p className="nota">Elige cada cuánto se realizará el cobro.</p>
                  <Opciones valores={PLANES} etiquetas={ETIQUETA_PLAN} columnas={2} valor={solicitud.planDePago} error={errores.planDePago}
                    alCambiar={(v) => { setSolicitud({ ...solicitud, planDePago: v }); setErrores((x) => ({ ...x, planDePago: undefined })); }} />
                  {errores.planDePago && <div className="alerta-formulario">{errores.planDePago}</div>}
                </div>
                <div className="tarjeta">
                  <div className="bloque">
                    <div className="bloque-titulo">Resumen <span>Precio por definir</span></div>
                    <ul>
                      <li><span>Paquete</span><span>{solicitud.paqueteHosting || '—'}</span></li>
                      <li><span>Periodicidad</span><span>{ETIQUETA_PLAN[solicitud.planDePago] || '—'}</span></li>
                      <li><span>Dominio</span><span>{solicitud.registrarDominio ? 'Registrar' : 'No'}</span></li>
                    </ul>
                  </div>
                </div>
              </div>
            </div>
          )}

          {paso === 2 && (
            <div className="con-lateral" style={{ gridTemplateColumns: 'minmax(0,1fr) 320px' }}>
              <div className="tarjeta">
                <h2>Datos del propietario</h2>
                <p className="nota">Ingresa la información de la persona o empresa propietaria del dominio.</p>
                <div className="campos">
                  <Campo etiqueta="Nombre completo" error={errores.nombreCompleto} ancho>
                    <input className="entrada" placeholder="Jorge Miguel Méndez Barón" value={propietario.nombreCompleto} onChange={p('nombreCompleto')} />
                  </Campo>
                  <Campo etiqueta="Correo electrónico" error={errores.correo} ayuda="El correo de tu cuenta de cliente">
                    <input className="entrada" value={propietario.correo} onChange={p('correo')} />
                  </Campo>
                  <Campo etiqueta="Teléfono" error={errores.telefono}>
                    <input className="entrada" placeholder="+57 312 456 7890" value={propietario.telefono} onChange={p('telefono')} />
                  </Campo>
                  <Campo etiqueta="Dominio" error={errores.nombreDominio} ancho>
                    <input className="entrada" placeholder="chibchamarket.com" value={propietario.nombreDominio} onChange={p('nombreDominio')} />
                  </Campo>
                </div>
                <div className="acciones-formulario">
                  <Boton secundario icono={null} onClick={alPortal}>Cancelar</Boton>
                  <Boton onClick={crearSolicitudRegistro}>Crear solicitud de registro</Boton>
                </div>
              </div>
              <div className="columna">
                <div className="tarjeta">
                  <div className="etiqueta-seccion">Dominio seleccionado</div>
                  <div className="seleccion-dominio">{propietario.nombreDominio || 'tudominio.com'}</div>
                  <CajaInfo titulo="Verifica los datos">Asegúrate de que los datos del propietario sean correctos antes de enviar la solicitud a validación.</CajaInfo>
                </div>
              </div>
            </div>
          )}

          {paso === 3 && (
            <div className="con-lateral" style={{ gridTemplateColumns: 'minmax(0,1fr) 320px' }}>
              <div className="tarjeta">
                <h2>Revisa tu solicitud</h2>
                <p className="nota">Confirma la información antes de enviarla a validación.</p>
                <div className="resumen-dominio">
                  <Globe size={20} />
                  <div><small>Dominio</small><strong>{propietario.nombreDominio}</strong></div>
                </div>
                <div className="filas-resumen">
                  <div><span>Propietario</span><span>{propietario.nombreCompleto}</span></div>
                  <div><span>Correo electrónico</span><span>{propietario.correo}</span></div>
                  <div><span>Teléfono</span><span>{propietario.telefono}</span></div>
                  <div><span>Estado de validación</span><span><span className="pill naranja">Pendiente</span></span></div>
                </div>
                <div className="acciones-formulario">
                  <Boton secundario icono="izquierda" onClick={() => setPaso(2)}>Editar datos</Boton>
                  <Boton onClick={enviarValidacion}>Enviar a validación</Boton>
                </div>
              </div>
              <div className="columna">
                <CajaInfo aviso titulo="Validación del dominio">
                  La solicitud se envía al verificador externo. La respuesta llega en pocos segundos (máximo 15).
                </CajaInfo>
              </div>
            </div>
          )}
        </>
      )}
      {ventana && <Ventana {...ventana} />}
    </Portal>
  );
}
