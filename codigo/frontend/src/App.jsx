import { Navigate, Route, Routes } from 'react-router-dom';
import Inicio from './paginas/Inicio.jsx';
import Registro from './paginas/Registro.jsx';
import IniciarSesion from './paginas/IniciarSesion.jsx';
import { PortalInicio, NuevaSolicitud, ReportarProblema } from './paginas/PortalCliente.jsx';
import { GestionClientesInicio, ConsultarClientes, ModificarCliente } from './paginas/GestionClientes.jsx';
import { RrhhInicio, ConsultarEmpleados, CrearEmpleado } from './paginas/GestionEmpleados.jsx';
import { UsuariosInicio, CrearUsuario } from './paginas/GestionUsuarios.jsx';
import { SoporteInicio, GestionTickets } from './paginas/ServicioTecnico.jsx';

export default function App() {
  return (
    <Routes>
      {/* Módulo 1 – Autorización de Usuario */}
      <Route path="/" element={<Inicio />} />
      <Route path="/registro" element={<Registro />} />
      <Route path="/iniciar-sesion" element={<IniciarSesion />} />
      {/* Módulo 2 – Portal de Cliente */}
      <Route path="/cliente" element={<PortalInicio />} />
      <Route path="/cliente/nueva-solicitud" element={<NuevaSolicitud />} />
      <Route path="/cliente/reportar-problema" element={<ReportarProblema />} />
      {/* Módulo 3 – Gestión de Clientes */}
      <Route path="/gestion-clientes" element={<GestionClientesInicio />} />
      <Route path="/gestion-clientes/consultar" element={<ConsultarClientes />} />
      <Route path="/gestion-clientes/modificar" element={<ModificarCliente />} />
      {/* Módulo 4 – Gestión de Empleados */}
      <Route path="/rrhh" element={<RrhhInicio />} />
      <Route path="/rrhh/consultar" element={<ConsultarEmpleados />} />
      <Route path="/rrhh/crear" element={<CrearEmpleado />} />
      {/* Módulo 5 – Gestión de Usuarios */}
      <Route path="/usuarios" element={<UsuariosInicio />} />
      <Route path="/usuarios/crear" element={<CrearUsuario />} />
      {/* Módulo 6 – Servicio Técnico */}
      <Route path="/soporte" element={<SoporteInicio />} />
      <Route path="/soporte/tickets" element={<GestionTickets />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
