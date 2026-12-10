import { NavLink, Outlet } from 'react-router-dom';

const links = [
  ['/', 'Inicio'],
  ['/empleados', 'Empleados'],
  ['/afiliaciones', 'Afiliaciones'],
  ['/prestamos', 'Préstamos'],
  ['/firmas', 'Firma OTP'],
  ['/nomina', 'Nómina'],
  ['/actualizaciones', 'Actualización de datos'],
];

export default function Layout() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">F</span>
          <div>
            <strong>Fondo FEM</strong>
            <small>Gestión de empleados</small>
          </div>
        </div>
        <nav aria-label="Navegación principal">
          {links.map(([to, label]) => (
            <NavLink key={to} to={to} end={to === '/'}>
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">Fondo de Empleados FEM</div>
      </aside>
      <main className="main-content">
        <header className="topbar">
          <div>
            <span className="eyebrow">Administración</span>
            <h1>Fondo de Empleados FEM</h1>
          </div>
          <span className="connection-indicator">Panel de gestión</span>
        </header>
        <section className="page-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
}
