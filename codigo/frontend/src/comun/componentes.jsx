import { useState } from 'react';
import { Info, CircleCheck, CircleAlert, Hourglass, Loader2, ArrowRight, ArrowLeft } from 'lucide-react';

export function Logo() {
  return (
    <div className="logo">
      <div className="logo-marca">c</div>
      Chibcha Web
    </div>
  );
}

export function Boton({ secundario, pequeno, icono = 'derecha', children, ...props }) {
  const clase = `boton${secundario ? ' secundario' : ''}${pequeno ? ' pequeno' : ''}`;
  return (
    <button type="button" className={clase} {...props}>
      {icono === 'derecha' && !secundario && <ArrowRight size={14} />}
      {icono === 'izquierda' && <ArrowLeft size={14} />}
      {icono && typeof icono !== 'string' && icono}
      {children}
    </button>
  );
}

/** Campo de formulario. Si tiene error, se resalta en rojo con el aviso (diagramas de actividades). */
export function Campo({ etiqueta, error, ayuda, ancho, children }) {
  return (
    <div className={`campo${error ? ' error' : ''}${ancho ? ' ancho' : ''}`}>
      <label>{etiqueta}</label>
      {children}
      {error ? <span className="mensaje-error">{error}</span> : ayuda ? <span className="ayuda">{ayuda}</span> : null}
    </div>
  );
}

export function CajaInfo({ titulo, children, aviso }) {
  return (
    <div className={`caja-info${aviso ? ' caja-aviso' : ''}`}>
      {aviso ? <CircleAlert size={15} /> : <Info size={15} />}
      <div>
        {titulo && <b>{titulo}</b>}
        {children}
      </div>
    </div>
  );
}

/**
 * Ventana emergente de los diagramas de actividades. tipo: 'exito' | 'error' | 'espera'.
 * botones: [{ texto, accion, secundario }]
 */
export function Ventana({ tipo = 'exito', titulo, mensaje, botones = [] }) {
  const Icono = tipo === 'error' ? CircleAlert : tipo === 'espera' ? Hourglass : CircleCheck;
  return (
    <div className="velo" role="dialog" aria-modal="true">
      <div className={`ventana ${tipo}`}>
        <div className="icono-ventana">
          {tipo === 'espera' ? <Loader2 size={20} className="girando" /> : <Icono size={20} />}
        </div>
        <h3>{titulo}</h3>
        <p>{mensaje}</p>
        <div className="botones">
          {botones.map((b) => (
            <Boton key={b.texto} secundario={b.secundario} icono={b.secundario ? null : 'derecha'} onClick={b.accion}>
              {b.texto}
            </Boton>
          ))}
        </div>
      </div>
    </div>
  );
}

export function Pasos({ actual }) {
  const nombres = ['Hosting y dominio', 'Propietario del dominio', 'Validar solicitud'];
  return (
    <div className="pasos">
      {nombres.map((n, i) => (
        <div key={n} className={`paso${i + 1 === actual ? ' actual' : ''}${i + 1 < actual ? ' hecho' : ''}`}>
          <span className="num">{i + 1 < actual ? '✓' : i + 1}</span>
          {n}
        </div>
      ))}
    </div>
  );
}

export function Opciones({ valores, valor, alCambiar, columnas = 3, error, etiquetas = {} }) {
  return (
    <div className={`opciones${error ? ' grupo-error' : ''}`} style={{ gridTemplateColumns: `repeat(${columnas}, 1fr)` }}>
      {valores.map((v) => (
        <div key={v} role="radio" aria-checked={valor === v} tabIndex={0} className={`opcion${valor === v ? ' activa' : ''}`}
          onClick={() => alCambiar(v)} onKeyDown={(e) => e.key === 'Enter' && alCambiar(v)}>
          <span className="punto" />
          {etiquetas[v] || v}
          <span className="ayuda-q">?</span>
        </div>
      ))}
    </div>
  );
}

// ---------- validación inmediata en el navegador, sin recargar la página ----------
export const reglas = {
  requerido: (nombre) => (v) => (v === undefined || v === null || String(v).trim() === '' ? `Falta completar el campo ${nombre}` : null),
  correo: (v) => (v && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v.trim()) ? 'El correo no tiene un formato válido' : null),
  telefono: (v) => (v && !/^\d{7,15}$/.test(v.replace(/[\s+()-]/g, '')) ? 'Ingresa un teléfono válido (7 a 15 dígitos)' : null),
  cedula: (v) => (v && !/^\d{5,15}$/.test(v.trim()) ? 'La cédula debe tener solo dígitos (5 a 15)' : null),
  url: (v) => (v && !/^(https?:\/\/)?([a-zA-Z0-9-]+\.)+[a-zA-Z]{2,}(\/.*)?$/.test(v.trim()) ? 'Ingresa una dirección web válida (p. ej. chibchamarket.com)' : null),
  dominio: (v) => (v && !/^([a-z0-9](-?[a-z0-9])*\.)+[a-z]{2,}$/.test(v.trim().toLowerCase()) ? 'Ingresa un dominio válido (p. ej. chibchamarket.com)' : null),
  minimo: (n) => (v) => (v && v.length < n ? `Debe tener al menos ${n} caracteres` : null),
};

/** Aplica las reglas de cada campo y devuelve { campo: mensaje } con el primer error de cada uno. */
export function validar(valores, definicion) {
  const errores = {};
  for (const [campo, lista] of Object.entries(definicion)) {
    for (const regla of lista) {
      const mensaje = regla(valores[campo]);
      if (mensaje) { errores[campo] = mensaje; break; }
    }
  }
  return errores;
}

/** Contador de intentos de los diagramas de actividades ("¿Lo ha intentado 3 veces?"). */
export function useIntentos(maximo = 3) {
  const [intentos, setIntentos] = useState(0);
  return {
    fallar: () => { const n = intentos + 1; setIntentos(n); return n >= maximo; },
    reiniciar: () => setIntentos(0),
    restantes: maximo - intentos,
  };
}

export const ETIQUETA_PRIORIDAD = { BAJA: 'Baja', MEDIO: 'Media', ALTA: 'Alta' };
export const ETIQUETA_PLAN = { MENSUAL: 'Mensual', TRIMESTRAL: 'Trimestral', SEMESTRAL: 'Semestral', ANUAL: 'Anual' };
export const idCorto = (uuid) => `TK-${String(uuid).replace(/-/g, '').slice(0, 5).toUpperCase()}`;
/** Texto de la tarjeta para mostrar en pantalla: solo los últimos 4 dígitos y la fecha de vencimiento. */
export const textoTarjeta = (tarjeta) => (tarjeta
  ? `**** ${String(tarjeta.numeroTarjeta ?? '').slice(-4)} · vence ${tarjeta.fechaExpiracion ?? ''}`
  : 'Sin tarjeta');
export const iniciales = (correo = '') => correo.split('@')[0].replace(/[^a-zA-Z]/g, '').slice(0, 2).toUpperCase() || 'CW';
