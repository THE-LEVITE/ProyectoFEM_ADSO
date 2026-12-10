package com.sena.adso.service;

import com.sena.adso.model.*;
import com.sena.adso.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PrestamoService {

    @Autowired private PrestamoRepository prestamoRepo;
    @Autowired private TipoPrestamoRepository tipoRepo;
    @Autowired private EmpleadoRepository empleadoRepo;
    @Autowired private PlanPagoRepository planPagoRepo;
    @Autowired private AfiliacionRepository afiliacionRepo; // NUEVO

    @Transactional
    public Prestamo solicitarPrestamo(Integer idEmpleado, Integer idTipo, BigDecimal monto, Integer plazo, Boolean descuentaNomina) {

        EmpleadoModel empleado = empleadoRepo.findById(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado con el ID: " + idEmpleado));

        TipoPrestamo tipo = tipoRepo.findById(idTipo)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de préstamo no válido con el ID: " + idTipo));

        // --- NUEVA VALIDACIÓN (RN-04) ---
        if (monto.compareTo(tipo.getMontoMax()) > 0) {
            throw new IllegalArgumentException("El monto supera el máximo permitido para " + tipo.getNombre());
        }
        if (plazo > tipo.getPlazoMax()) {
            throw new IllegalArgumentException("El plazo supera el máximo permitido (" + tipo.getPlazoMax() + " meses)");
        }

        BigDecimal tasaMensual = tipo.getTasa().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal cuota = calcularCuota(monto, tasaMensual, plazo);

        // --- NUEVA VALIDACIÓN (RN-05) Capacidad de Endeudamiento ---
        AfiliacionModel afiliacion = afiliacionRepo.findByIdEmpleado(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("El empleado no está afiliado al fondo."));
        
        BigDecimal cuotasVigentes = prestamoRepo.sumCuotasVigentes(idEmpleado);
        BigDecimal limitePermitido = BigDecimal.valueOf(empleado.getSalario()).multiply(new BigDecimal("0.50"));
        BigDecimal nuevoTotalDeuda = cuotasVigentes.add(BigDecimal.valueOf(afiliacion.getAporteMensual())).add(cuota);

        if (nuevoTotalDeuda.compareTo(limitePermitido) > 0) {
            throw new IllegalArgumentException("Capacidad de endeudamiento superada. Límite: 50% de su salario.");
        }
        // -------------------------------------------------------------

        Prestamo prestamo = new Prestamo();
        prestamo.setIdEmpleado(empleado.getId());
        prestamo.setTipo(tipo);
        prestamo.setMonto(monto);
        prestamo.setPlazoMeses(plazo);
        prestamo.setTasa(tipo.getTasa());
        prestamo.setCuotaMensual(cuota);
        prestamo.setDescuentaNomina(descuentaNomina != null ? descuentaNomina : true);
        prestamo.setEstado("solicitado");
        prestamo.setFechaSolicitud(LocalDate.now());

        Prestamo prestamoGuardado = prestamoRepo.save(prestamo);
        List<PlanPago> plan = generarPlanPagos(prestamoGuardado, tasaMensual);
        planPagoRepo.saveAll(plan);
        prestamoGuardado.setPlanPagos(plan);

        return prestamoGuardado;
    }

    private BigDecimal calcularCuota(BigDecimal monto, BigDecimal tasa, int plazo) {
        double i = tasa.doubleValue();
        if (i == 0) {
            return monto.divide(BigDecimal.valueOf(plazo), 2, RoundingMode.HALF_UP);
        }
        double factor = i / (1 - Math.pow(1 + i, -plazo));
        return BigDecimal.valueOf(monto.doubleValue() * factor).setScale(2, RoundingMode.HALF_UP);
    }

    private List<PlanPago> generarPlanPagos(Prestamo prestamo, BigDecimal tasaMensual) {
        List<PlanPago> plan = new ArrayList<>();
        double saldo = prestamo.getMonto().doubleValue();
        double i = tasaMensual.doubleValue();
        double cuota = prestamo.getCuotaMensual().doubleValue();

        for (int k = 1; k <= prestamo.getPlazoMeses(); k++) {
            double interes = saldo * i;
            double abono = cuota - interes;
            saldo -= abono;

            if (k == prestamo.getPlazoMeses()) {
                saldo = 0;
            }

            PlanPago pago = new PlanPago();
            pago.setPrestamo(prestamo);
            pago.setNumeroCuota(k);
            pago.setFechaPago(prestamo.getFechaSolicitud().plusMonths(k));
            pago.setCuota(BigDecimal.valueOf(cuota).setScale(2, RoundingMode.HALF_UP));
            pago.setInteres(BigDecimal.valueOf(interes).setScale(2, RoundingMode.HALF_UP));
            pago.setAbonoCapital(BigDecimal.valueOf(abono).setScale(2, RoundingMode.HALF_UP));
            pago.setSaldo(BigDecimal.valueOf(Math.max(saldo, 0)).setScale(2, RoundingMode.HALF_UP));
            plan.add(pago);
        }
        return plan;
    }

    public List<Prestamo> listarPrestamos() {
        return prestamoRepo.findAll();
    }
}