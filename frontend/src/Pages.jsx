import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api, useResource } from './api';
import { showError, showSuccess, showWarning } from './alerts';

const money = (value) => new Intl.NumberFormat('es-CO', {
  style: 'currency',
  currency: 'COP',
  maximumFractionDigits: 0,
}).format(Number(value) || 0);

function PageTitle({ eyebrow, title, description }) {
  return (
    <div className="page-title">
      <div>
        <span className="eyebrow">{eyebrow}</span>
        <h2>{title}</h2>
        {description && <p>{description}</p>}
      </div>
    </div>
  );
}

function ErrorMessage({ children }) {
  return children ? <p className="notice error" role="alert">{children}</p> : null;
}

function SuccessMessage({ children }) {
  return children ? <p className="notice success" role="status">{children}</p> : null;
}

function EmptyState({ children }) {
  return <div className="empty-state">{children}</div>;
}

export function Dashboard() {
  const { data: empleados } = useResource('/api/emple/empleados');
  const { data: prestamos } = useResource('/api/prestamos/listar');
  const pendientes = prestamos.filter((item) => item.estado === 'solicitado').length;
  const summary = [
    { label: 'Empleados activos', value: empleados.length, href: '/empleados' },
    { label: 'Préstamos registrados', value: prestamos.length, href: '/prestamos' },
    { label: 'Firmas pendientes', value: pendientes, href: '/firmas' },
  ];

  return (
    <>
      <PageTitle eyebrow="Resumen" title="Bienvenido" description="Administra las operaciones del Fondo FEM desde un solo lugar." />
      <div className="summary-grid">
        {summary.map((item) => (
          <Link className="summary-card" to={item.href} key={item.label}>
            <span>{item.label}</span>
            <strong>{item.value}</strong>
            <small>Ver módulo →</small>
          </Link>
        ))}
      </div>
      <div className="panel welcome-panel">
        <span className="eyebrow">Flujo de trabajo</span>
        <h3>Solicita, firma y liquida</h3>
        <p>Registra empleados y afiliaciones, solicita préstamos y completa las firmas requeridas antes de generar la nómina.</p>
        <Link className="button" to="/prestamos">Ir a préstamos</Link>
      </div>
    </>
  );
}

export function Empleados() {
  const { data: empleados, error, reload } = useResource('/api/emple/empleados', true);
  const { data: cargos } = useResource('/api/cargos', true);
  const [editando, setEditando] = useState(null);

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form).entries());
    
    const payload = {
      documento: values.documento,
      nombres: values.nombres,
      apellidos: values.apellidos,
      celular: values.celular,
      correo: values.correo,
      direccion: values.direccion,
      fecha_nacimiento: values.fecha_nacimiento,
      cargo: { id: Number(values.cargoId) },
      salario: Number(values.salario),
      activo: true,
    };

    try {
      if (editando) {
        await api(`/api/emple/edit/${editando.id}`, { method: 'PUT', body: JSON.stringify(payload) });
        void showSuccess('Empleado actualizado', 'Los datos se guardaron correctamente.');
        setEditando(null);
      } else {
        await api('/api/emple/create', { method: 'POST', body: JSON.stringify(payload) });
        void showSuccess('Empleado registrado', 'El empleado se guardó correctamente.');
      }
      form.reset();
      await reload();
    } catch (requestError) {
      void showError(requestError);
    }
  }

  async function inactivarEmpleado(id) {
    if(!window.confirm('¿Seguro que deseas inactivar a este empleado?')) return;
    try {
      await api(`/api/emple/inactivar/${id}`, { method: 'PUT' });
      void showSuccess('Empleado inactivado', 'El empleado ya no aparecerá en la lista.');
      await reload();
    } catch (requestError) {
      void showError(requestError);
    }
  }

  function prepararEdicion(empleado) {
    setEditando(empleado);
    window.scrollTo({ top: 0, behavior: 'smooth' }); 
  }

  return (
    <>
      <PageTitle eyebrow="Personas" title="Empleados" description="Registra, edita e inactiva empleados." />
      <div className="content-grid">
        <div className="panel">
          <h3>{editando ? 'Editar empleado' : 'Registrar empleado'}</h3>
          <form className="form-grid" onSubmit={submit}>
            <label>Documento<input name="documento" required defaultValue={editando?.documento || ''} /></label>
            <label>Nombres<input name="nombres" required defaultValue={editando?.nombres || ''} /></label>
            <label>Apellidos<input name="apellidos" required defaultValue={editando?.apellidos || ''} /></label>
            <label>Celular<input name="celular" required defaultValue={editando?.celular || ''} /></label>
            <label>Correo<input type="email" name="correo" defaultValue={editando?.correo || ''} /></label>
            <label>Dirección<input name="direccion" defaultValue={editando?.direccion || ''} /></label>
            <label>Fecha de nacimiento<input type="date" name="fecha_nacimiento" required defaultValue={editando?.fecha_nacimiento || ''} /></label>
            <label>Cargo
              <select name="cargoId" required defaultValue={editando?.cargo?.id || ""}>
                <option value="" disabled>Selecciona un cargo</option>
                {cargos.map((cargo) => <option key={cargo.id} value={cargo.id}>{cargo.nombre}</option>)}
              </select>
            </label>
            <label>Salario<input type="number" name="salario" min="0" step="0.01" required defaultValue={editando?.salario || ''} /></label>
            <div className="form-actions">
              <button className="button" type="submit">{editando ? 'Guardar Cambios' : 'Guardar empleado'}</button>
              {editando && <button className="button secondary" type="button" onClick={() => setEditando(null)}>Cancelar</button>}
            </div>
          </form>
        </div>
        
        <div className="panel table-panel">
          <div className="panel-heading"><h3>Empleados activos</h3><button className="button secondary" onClick={reload}>Actualizar</button></div>
          <div className="table-scroll">
            <table>
              <thead><tr><th>Documento</th><th>Nombre</th><th>Correo</th><th>Salario</th><th>Acciones</th></tr></thead>
              <tbody>
                {empleados.map((empleado) => (
                  <tr key={empleado.id}>
                    <td>{empleado.documento}</td>
                    <td>{empleado.nombres} {empleado.apellidos}</td>
                    <td>{empleado.correo || '—'}</td>
                    <td>{money(empleado.salario)}</td>
                    <td style={{ display: 'flex', gap: '8px' }}>
                      <button className="button secondary" style={{ padding: '5px 10px', fontSize: '12px' }} onClick={() => prepararEdicion(empleado)}>Editar</button>
                      <button className="button danger" style={{ padding: '5px 10px', fontSize: '12px' }} onClick={() => inactivarEmpleado(empleado.id)}>Inactivar</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {!empleados.length && !error && <EmptyState>No hay empleados para mostrar.</EmptyState>}
          </div>
        </div>
      </div>
    </>
  );
}

export function Afiliaciones() {
  const { data: afiliaciones, error, reload } = useResource('/api/afi/afiliaciones', true);
  const { data: empleados } = useResource('/api/emple/empleados', true);

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form).entries());
    try {
      await api('/api/afi/Crear', {
        method: 'POST',
        body: JSON.stringify({
          empleado: Number(values.idEmpleado),
          aporteMensual: Number(values.aporteMensual),
          fechaAfiliacion: values.fechaAfiliacion,
          activa: true,
          saldoAhorro: 0,
        }),
      });
      form.reset();
      void showSuccess('Afiliación creada', 'La afiliación se guardó correctamente.');
      await reload();
    } catch (requestError) {
      void showError(requestError);
    }
  }

  async function inactivarAfiliacion(id) {
    if(!window.confirm('¿Seguro que deseas inactivar esta afiliación?')) return;
    try {
      await api(`/api/afi/inactivar/${id}`, { method: 'PUT' });
      void showSuccess('Afiliación inactivada', 'La afiliación se desactivó correctamente.');
      await reload();
    } catch (requestError) {
      void showError(requestError);
    }
  }

  return (
    <>
      <PageTitle eyebrow="Ahorro" title="Afiliaciones" description="Registra afiliaciones activas y consulta sus aportes mensuales." />
      <div className="content-grid">
        <div className="panel">
          <h3>Nueva afiliación</h3>
          <form className="form-grid" onSubmit={submit}>
            <label>Empleado<select name="idEmpleado" required defaultValue="">
              <option value="" disabled>Selecciona un empleado</option>
              {empleados.map((empleado) => <option key={empleado.id} value={empleado.id}>{empleado.nombres} {empleado.apellidos}</option>)}
            </select></label>
            <label>Aporte mensual<input name="aporteMensual" type="number" min="0" step="0.01" required /></label>
            <label>Fecha de afiliación<input name="fechaAfiliacion" type="date" required /></label>
            <div className="form-actions"><button className="button" type="submit">Crear afiliación</button></div>
          </form>
        </div>
        <div className="panel table-panel">
          <div className="panel-heading"><h3>Afiliaciones activas</h3><button className="button secondary" onClick={reload}>Actualizar</button></div>
          <div className="table-scroll">
            <table>
              <thead><tr><th>ID</th><th>Empleado</th><th>Fecha</th><th>Aporte mensual</th><th>Saldo ahorro</th><th>Acciones</th></tr></thead>
              <tbody>
                {afiliaciones.map((item) => (
                  <tr key={item.id}>
                    <td>{item.id}</td><td>{item.empleado}</td><td>{item.fechaAfiliacion}</td>
                    <td>{money(item.aporteMensual)}</td><td>{money(item.saldoAhorro)}</td>
                    <td>
                      <button className="button danger" style={{ padding: '5px 10px', fontSize: '12px' }} onClick={() => inactivarAfiliacion(item.id)}>Inactivar</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {!afiliaciones.length && !error && <EmptyState>No hay afiliaciones activas.</EmptyState>}
          </div>
        </div>
      </div>
    </>
  );
}

export function Prestamos() {
  const { data: prestamos, error, reload } = useResource('/api/prestamos/listar', true);
  const { data: empleados } = useResource('/api/emple/empleados', true);
  const { data: tipos } = useResource('/api/tipos-prestamo', true);

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form).entries());
    try {
      const prestamo = await api('/api/prestamos/solicitar', {
        method: 'POST',
        body: JSON.stringify({
          idEmpleado: Number(values.idEmpleado),
          idTipo: Number(values.idTipo),
          monto: Number(values.monto),
          plazoMeses: Number(values.plazoMeses),
          descuentaNomina: values.descuentaNomina === 'true',
        }),
      });
      form.reset();
      void showSuccess(
        'Solicitud creada',
        `Préstamo #${prestamo.id} registrado con ${prestamo.planPagos?.length || 0} cuotas.`,
      );
      await reload();
    } catch (requestError) {
      void showError(requestError);
    }
  }

  return (
    <>
      <PageTitle eyebrow="Crédito" title="Préstamos" description="Crea solicitudes y consulta el plan de amortización de cada préstamo." />
      <div className="panel">
        <h3>Solicitar préstamo</h3>
        <form className="form-grid loan-form" onSubmit={submit}>
          <label>Empleado<select name="idEmpleado" required defaultValue=""><option value="" disabled>Selecciona un empleado</option>{empleados.map((e) => <option key={e.id} value={e.id}>{e.nombres} {e.apellidos}</option>)}</select></label>
          <label>Tipo<select name="idTipo" required defaultValue=""><option value="" disabled>Selecciona el tipo</option>{tipos.map((tipo) => <option key={tipo.idTipo} value={tipo.idTipo}>{tipo.nombre}</option>)}</select></label>
          <label>Monto<input type="number" name="monto" min="1" step="0.01" required /></label>
          <label>Plazo (meses)<input type="number" name="plazoMeses" min="1" required /></label>
          <label>Descontar por nómina<select name="descuentaNomina" defaultValue="true"><option value="true">Sí</option><option value="false">No</option></select></label>
          <div className="form-actions"><button className="button" type="submit">Enviar solicitud</button></div>
        </form>
      </div>
      <div className="panel table-panel">
        <div className="panel-heading"><h3>Solicitudes y plan de pagos</h3><button className="button secondary" onClick={reload}>Actualizar</button></div>
        {!prestamos.length && !error && <EmptyState>No hay préstamos registrados.</EmptyState>}
        {prestamos.map((prestamo) => (
          <article className="loan-card" key={prestamo.id}>
            <div className="loan-heading">
              <div><h4>Préstamo #{prestamo.id}</h4><span>Empleado #{prestamo.idEmpleado} · {prestamo.tipo?.nombre || 'Tipo registrado'}</span></div>
              <span className={`status status-${prestamo.estado}`}>{prestamo.estado}</span>
            </div>
            <div className="loan-facts"><span>Monto <b>{money(prestamo.monto)}</b></span><span>Cuota <b>{money(prestamo.cuotaMensual)}</b></span><span>Plazo <b>{prestamo.plazoMeses} meses</b></span></div>
            {prestamo.planPagos?.length > 0 && (
              <details><summary>Ver plan de pagos ({prestamo.planPagos.length} cuotas)</summary>
                <div className="table-scroll"><table><thead><tr><th>Cuota</th><th>Fecha</th><th>Cuota</th><th>Interés</th><th>Abono capital</th><th>Saldo</th></tr></thead>
                  <tbody>{prestamo.planPagos.map((pago) => <tr key={pago.id}><td>{pago.numeroCuota}</td><td>{pago.fechaPago}</td><td>{money(pago.cuota)}</td><td>{money(pago.interes)}</td><td>{money(pago.abonoCapital)}</td><td>{money(pago.saldo)}</td></tr>)}</tbody>
                </table></div>
              </details>
            )}
            {prestamo.estado === 'aprobado' && (
              <div style={{ marginTop: '1rem' }}>
                <button 
                  className="button secondary" 
                  style={{ padding: '8px 16px' }}
                  onClick={() => window.open(`http://localhost:8080/api/prestamos/${prestamo.id}/pdf`, '_blank')}
                >
                  📄 Descargar Pagaré (PDF)
                </button>
              </div>
            )}
          </article>
        ))}
      </div>
    </>
  );
}

export function Firmas() {
  const { data: prestamos, error, reload } = useResource('/api/firmas/prestamos-pendientes', true);
  const [selectedId, setSelectedId] = useState('');
  const [codes, setCodes] = useState({ empleado: '', gerente: '' });
  const [status, setStatus] = useState('');
  const selected = prestamos.find((item) => String(item.id) === String(selectedId));

  async function sendOtp(firmante) {
    try {
      const result = await api('/api/firmas/otp', {
        method: 'POST',
        body: JSON.stringify({ referenciaId: Number(selectedId), firmante }),
      });

      if (result.enviadoReal) {
        void showSuccess('¡WhatsApp Enviado!', result.mensajeEnvio);
      } else {
        void showWarning(
          'Modo Demostración', 
          `${result.mensajeEnvio} <br><br> <b style="font-size: 24px;">${result.codigoOtp}</b>`
        );
      }
    } catch (requestError) {
      void showError(requestError);
    }
  }

  async function verifyOtp(firmante) {
    try {
      const result = await api('/api/firmas/verificar', {
        method: 'POST',
        body: JSON.stringify({
          referenciaId: Number(selectedId),
          firmante,
          codigoOtp: codes[firmante],
        }),
      });
      if (result.valido) {
        setStatus(result.mensaje);
        void showSuccess('Firma validada', result.mensaje);
      } else {
        void showError(result.mensaje);
      }
      if (result.estadoPrestamo === 'aprobado') await reload();
    } catch (requestError) {
      void showError(requestError);
    }
  }

  return (
    <>
      <PageTitle eyebrow="Aprobaciones" title="Firma OTP" description="Cada préstamo requiere la firma del empleado y del gerente para quedar aprobado." />
      <div className="panel otp-panel">
        <div className="panel-heading"><h3>Préstamo pendiente de firma</h3><button className="button secondary" onClick={reload}>Actualizar lista</button></div>
        {prestamos.length ? (
          <>
            <label className="select-loan">Selecciona una solicitud
              <select value={selectedId} onChange={(event) => { setSelectedId(event.target.value); setCodes({ empleado: '', gerente: '' }); setStatus(''); }}>
                <option value="">Selecciona un préstamo</option>
                {prestamos.map((loan) => <option key={loan.id} value={loan.id}>#{loan.id} · Empleado #{loan.idEmpleado} · {money(loan.monto)}</option>)}
              </select>
            </label>
            {selected && <div className="selected-loan"><b>Préstamo #{selected.id}</b><span>{money(selected.monto)} · {selected.plazoMeses} meses · Estado: {selected.estado}</span></div>}
            
            {selected && <div className="signer-grid">
              {['empleado', 'gerente'].map((role) => (
                <div className="signer-card" key={role}>
                  <span className="eyebrow">Firma requerida</span>
                  <h4>{role === 'empleado' ? 'Empleado' : 'Gerente'}</h4>
                  <button className="button secondary full-width" onClick={() => sendOtp(role)}>
                    Enviar OTP por WhatsApp al {role === 'empleado' ? 'Empleado' : 'Gerente'}
                  </button>
                  
                  <label>Código OTP<input inputMode="numeric" maxLength="6" value={codes[role]} onChange={(event) => setCodes((current) => ({ ...current, [role]: event.target.value.replace(/\D/g, '').slice(0, 6) }))} placeholder="Ingresa 6 dígitos" /></label>
                  <button className="button full-width" disabled={codes[role].length !== 6} onClick={() => verifyOtp(role)}>Validar firma</button>
                </div>
              ))}
            </div>}
          </>
        ) : !error ? <EmptyState>No hay préstamos solicitados pendientes de firma.</EmptyState> : null}
        {status.includes('aprobado') && <div className="approved-banner">Préstamo aprobado: ya se registraron las dos firmas requeridas.</div>}
      </div>
      <div className="info-note"><strong>Regla de aprobación:</strong> el estado cambia a aprobado únicamente cuando hay una firma válida de empleado y otra de gerente para el mismo préstamo.</div>
    </>
  );
}


export function Nomina() {
  const defaultPeriod = `${new Date().getFullYear()}-${String(new Date().getMonth() + 1).padStart(2, '0')}`;
  const [period, setPeriod] = useState(defaultPeriod);
  const [discounts, setDiscounts] = useState([]);
  const [total, setTotal] = useState(0);

  async function loadPeriod(event) {
    event?.preventDefault();
    try {
      const result = await api(`/api/nomina/listar?periodo=${encodeURIComponent(period)}`);
      setDiscounts(result.descuentos || []);
      setTotal(result.total || 0);
      void showSuccess('Nómina consultada', `Se cargó la información del periodo ${period}.`);
    } catch (requestError) {
      void showError(requestError);
    }
  }

  async function generate() {
    try {
      const result = await api('/api/nomina/generar', {
        method: 'POST',
        body: JSON.stringify({ periodo: period }),
      });
      setDiscounts(result.descuentos || []);
      setTotal(result.total || 0);
      void showSuccess(
        'Nómina generada',
        `Se generaron ${result.descuentos?.length || 0} descuentos nuevos para ${period}.`,
      );
    } catch (requestError) {
      void showError(requestError);
    }
  }

  const byEmployee = discounts.reduce((totals, item) => {
    totals[item.idEmpleado] = (totals[item.idEmpleado] || 0) + Number(item.monto || 0);
    return totals;
  }, {});

  return (
    <>
      <PageTitle eyebrow="Liquidación" title="Nómina" description="Genera aportes mensuales y cuotas de préstamos aprobados con descuento de nómina." />
      <div className="panel">
        <div className="payroll-controls">
          <label>Periodo<input type="month" value={period} onChange={(event) => setPeriod(event.target.value)} /></label>
          <button className="button secondary" onClick={loadPeriod}>Consultar periodo</button>
          <button className="button" onClick={generate}>Generar nómina</button>
        </div>
        <div className="payroll-total"><span>Total descontado · {period || '—'}</span><strong>{money(total)}</strong></div>
      </div>
      <div className="summary-grid compact">
        {Object.entries(byEmployee).map(([employeeId, amount]) => (
          <div className="summary-card static" key={employeeId}><span>Empleado #{employeeId}</span><strong>{money(amount)}</strong><small>Total del periodo</small></div>
        ))}
      </div>
      <div className="panel table-panel">
        <h3>Detalle de descuentos</h3>
        <div className="table-scroll"><table><thead><tr><th>Empleado</th><th>Periodo</th><th>Concepto</th><th>Préstamo</th><th>Monto</th><th>Generado</th></tr></thead>
          <tbody>{discounts.map((item) => <tr key={item.id}><td>#{item.idEmpleado}</td><td>{item.periodo}</td><td>{item.concepto}</td><td>{item.idPrestamo || '—'}</td><td>{money(item.monto)}</td><td>{item.generadoEl ? new Date(item.generadoEl).toLocaleString('es-CO') : '—'}</td></tr>)}</tbody>
        </table>{!discounts.length && <EmptyState>No hay descuentos para este periodo.</EmptyState>}</div>
      </div>
    </>
  );
}

export function Actualizaciones() {
  const { data: actualizaciones, error, reload } = useResource('/api/actualizaciones');
  const { data: empleados } = useResource('/api/emple/empleados');
  const [failure, setFailure] = useState('');
  const [message, setMessage] = useState('');
  const [otpCode, setOtpCode] = useState(''); // <-- ESTADO PARA OTP

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form).entries());
    try {
      setFailure('');
      const datosNuevos = JSON.parse(values.datosNuevos);
      await api('/api/actualizaciones', {
        method: 'POST',
        body: JSON.stringify({ idEmpleado: Number(values.idEmpleado), datosNuevos }),
      });
      form.reset();
      setMessage('Solicitud de actualización creada.');
      await reload();
    } catch (requestError) {
      setFailure(requestError instanceof SyntaxError ? 'datos_nuevos debe ser un objeto JSON válido.' : requestError.message);
      setMessage('');
    }
  }

  async function resolve(id, decision) {
    try {
      setFailure('');
      // Enviamos el código OTP al backend
      await api(`/api/actualizaciones/${id}/resolver`, {
        method: 'PUT',
        body: JSON.stringify({ decision, codigoOtp: otpCode }),
      });
      setMessage(`Solicitud ${decision}.`);
      setOtpCode(''); // Limpiamos el input
      await reload();
    } catch (requestError) {
      setFailure(requestError.message);
      setMessage('');
    }
  }

  return (
    <>
      <PageTitle eyebrow="Autoservicio" title="Actualización de datos" description="Registra cambios solicitados y aprueba o rechaza cada solicitud." />
      <div className="content-grid">
        <div className="panel">
          <h3>Nueva solicitud</h3>
          <form className="form-grid" onSubmit={submit}>
            <label>Empleado<select name="idEmpleado" required defaultValue=""><option value="" disabled>Selecciona un empleado</option>{empleados.map((e) => <option key={e.id} value={e.id}>{e.nombres} {e.apellidos}</option>)}</select></label>
            <label>Datos nuevos (JSON)
              <textarea name="datosNuevos" required rows="7" defaultValue={'{\n  "correo": ""\n}'} />
              <small>Claves permitidas: nombres, apellidos, documento, celular, correo, direccion, fecha_nacimiento, salario, activo y cargo_id.</small>
            </label>
            <div className="form-actions"><button className="button" type="submit">Crear solicitud</button></div>
          </form>
          <ErrorMessage>{failure}</ErrorMessage><SuccessMessage>{message}</SuccessMessage>
        </div>
        <div className="panel table-panel">
          <div className="panel-heading"><h3>Solicitudes de actualización</h3><button className="button secondary" onClick={reload}>Actualizar</button></div>
          <ErrorMessage>{error}</ErrorMessage>
          {!actualizaciones.length && !error && <EmptyState>No hay solicitudes de actualización.</EmptyState>}
          {actualizaciones.map((item) => (
            <article className="update-card" key={item.id}>
              <div className="loan-heading"><b>Solicitud #{item.id} · Empleado #{item.idEmpleado}</b><span className={`status status-${item.estado}`}>{item.estado}</span></div>
              <pre>{JSON.stringify(item.datosNuevos, null, 2)}</pre>
              <div className="button-row">
                {item.estado === 'pendiente' && (
                  <>
                    {/* INPUT PARA EL CÓDIGO OTP */}
                    <input 
                      type="text" 
                      placeholder="Código OTP" 
                      value={otpCode} 
                      onChange={(e) => setOtpCode(e.target.value)} 
                      style={{ marginRight: '10px', padding: '8px', borderRadius: '4px', border: '1px solid #ccc' }}
                    />
                    <button className="button" onClick={() => resolve(item.id, 'aprobada')}>Aprobar y aplicar</button>
                    <button className="button danger" onClick={() => resolve(item.id, 'rechazada')}>Rechazar</button>
                  </>
                )}
              </div>
            </article>
          ))}
        </div>
      </div>
    </>
  );
}