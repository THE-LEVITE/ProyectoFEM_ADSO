import { BrowserRouter, Route, Routes } from 'react-router-dom';
import Layout from './Layout';
import {
  Actualizaciones,
  Afiliaciones,
  Dashboard,
  Empleados,
  Firmas,
  Nomina,
  Prestamos,
} from './Pages';
import './App.css';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Dashboard />} />
          <Route path="empleados" element={<Empleados />} />
          <Route path="afiliaciones" element={<Afiliaciones />} />
          <Route path="prestamos" element={<Prestamos />} />
          <Route path="firmas" element={<Firmas />} />
          <Route path="nomina" element={<Nomina />} />
          <Route path="actualizaciones" element={<Actualizaciones />} />
          <Route path="*" element={<Dashboard />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
