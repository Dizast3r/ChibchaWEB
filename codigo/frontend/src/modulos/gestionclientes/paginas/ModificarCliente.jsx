import { Search, CircleCheck } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Boton, Campo, Ventana, reglas, validar, useIntentos } from '../../../comun/componentes.jsx';
import { Encabezado } from '../../../comun/estructura.jsx';
import { mensajeError } from '../../../comun/http.js';
import { Modulo, useClientes } from '../Modulo.jsx';
import { api } from '../api.js';

/** Búsqueda de un cliente por cédula y modificación de sus datos de contacto. */
export function ModificarCliente() {
  const navegar = useNavigate();
  const [ventana, setVentana] = useState(null);
  const volver = () => navegar('/gestion-clientes');
  const clientes = useClientes(setVentana, volver);
  const [cedula, setCedula] = useState('');
  const [cliente, setCliente] = useState(null);
  const [datos, setDatos] = useState({ direccion: '', telefono: '', urlSitioWeb: '' });
  const [errores, setErrores] = useState({});
  const [enviando, setEnviando] = useState(false);
  const intentos = useIntentos();
  const cerrar = () => setVentana(null);

  function buscar() {
    const error = reglas.requerido('cédula')(cedula) || reglas.cedula(cedula);
    setErrores(error ? { cedula: error } : {});
    if (error) return;
    const encontrado = (clientes || []).find((c) => c.cedula === cedula.trim());
    if (!encontrado) {
      setCliente(null);
      setVentana({ tipo: 'error', titulo: 'Cliente no encontrado', mensaje: 'No se encontró cliente con esa cédula, ingresa la cédula correcta.',
        botones: [{ texto: 'Cerrar', secundario: true, accion: cerrar }] });
      return;
    }
    setCliente(encontrado);
    setDatos({ direccion: encontrado.direccion, telefono: encontrado.telefono, urlSitioWeb: encontrado.urlSitioWeb });
  }

  async function guardar() {
    const encontrados = validar(datos, {
      direccion: [reglas.requerido('dirección')],
      telefono: [reglas.requerido('teléfono'), reglas.telefono],
      urlSitioWeb: [reglas.requerido('URL del sitio web'), reglas.url],
    });
    setErrores(encontrados);
    if (Object.keys(encontrados).length) {
      if (intentos.fallar()) {
        setVentana({ tipo: 'error', titulo: 'No se pudo modificar', mensaje: 'Se alcanzaron 3 intentos con datos incompletos o inválidos.',
          botones: [{ texto: 'Regresar', secundario: true, accion: volver }] });
      }
      return;
    }
    setEnviando(true);
    const r = await api.modificarCliente({ cedula: cliente.cedula, ...datos });
    setEnviando(false);
    if (r.ok) {
      setVentana({ tipo: 'exito', titulo: 'Cliente modificado correctamente', mensaje: 'Los datos del cliente se actualizaron.', botones: [{ texto: 'Cerrar', accion: volver }] });
    } else {
      setVentana({ tipo: 'error', titulo: 'Error al modificar', mensaje: mensajeError(r, 'Ocurrió un error inesperado al modificar, intenta más tarde.'),
        botones: [{ texto: 'Aceptar', secundario: true, accion: cerrar }] });
    }
  }

  return (
    <Modulo>
      <Encabezado miga="Gestión de clientes / Modificar cliente" titulo="Modificar cliente" subtitulo="Busca el cliente por su cédula y actualiza los datos autorizados." />
      <div className="tarjeta" style={{ marginBottom: 20 }}>
        <h2>Buscar cliente</h2>
        <p className="nota">Ingresa la cédula del cliente que solicitó la modificación.</p>
        <div style={{ display: 'flex', gap: 12, alignItems: 'flex-start' }}>
          <div style={{ flex: 1 }}>
            <Campo error={errores.cedula}>
              <input className="entrada" placeholder="1034567890" value={cedula} onChange={(e) => setCedula(e.target.value)}
                onKeyDown={(e) => e.key === 'Enter' && buscar()} />
            </Campo>
          </div>
          <Boton icono={<Search size={14} />} onClick={buscar} disabled={!clientes}>Buscar cliente</Boton>
        </div>
        {cliente && <div style={{ display: 'flex', gap: 8, alignItems: 'center', color: 'var(--verde)', fontSize: 12.5, marginTop: 12 }}>
          <CircleCheck size={15} /> Cliente encontrado: {cliente.usuario?.correo}</div>}
      </div>
      {cliente && (
        <div className="tarjeta">
          <h2>Datos del cliente</h2>
          <p className="nota">Solo se pueden modificar los datos autorizados.</p>
          <div className="campos">
            <Campo etiqueta="Correo electrónico"><input className="entrada" readOnly value={cliente.usuario?.correo ?? ''} /></Campo>
            <Campo etiqueta="Cliente"><input className="entrada" readOnly value={`${cliente.nombres} ${cliente.apellidos}`} /></Campo>
            <Campo etiqueta="Cédula"><input className="entrada" readOnly value={cliente.cedula} /></Campo>
            <Campo etiqueta="Teléfono" error={errores.telefono}>
              <input className="entrada" value={datos.telefono} onChange={(e) => setDatos({ ...datos, telefono: e.target.value })} />
            </Campo>
            <Campo etiqueta="URL del sitio web" error={errores.urlSitioWeb}>
              <input className="entrada" value={datos.urlSitioWeb} onChange={(e) => setDatos({ ...datos, urlSitioWeb: e.target.value })} />
            </Campo>
            <Campo etiqueta="Dirección" error={errores.direccion} ancho>
              <input className="entrada" value={datos.direccion} onChange={(e) => setDatos({ ...datos, direccion: e.target.value })} />
            </Campo>
          </div>
          <div className="acciones-formulario">
            <Boton secundario icono={null} onClick={volver}>Cancelar</Boton>
            <Boton onClick={guardar} disabled={enviando}>Guardar cambios</Boton>
          </div>
        </div>
      )}
      {ventana && <Ventana {...ventana} />}
    </Modulo>
  );
}
