package com.sena.adso.service;

import com.sena.adso.model.AfiliacionModel;
import com.sena.adso.model.DescuentoNomina;
import com.sena.adso.model.PlanPago;
import com.sena.adso.model.Prestamo;
import com.sena.adso.repository.AfiliacionRepository;
import com.sena.adso.repository.DescuentoNominaRepository;
import com.sena.adso.repository.PlanPagoRepository;
import com.sena.adso.repository.PrestamoRepository;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DescuentoNominaService {

    private static final String CONCEPTO_APORTE = "Aporte afiliación";

    private final AfiliacionRepository afiliacionRepository;
    private final PrestamoRepository prestamoRepository;
    private final PlanPagoRepository planPagoRepository;
    private final DescuentoNominaRepository descuentoRepository;

    public DescuentoNominaService(
            AfiliacionRepository afiliacionRepository,
            PrestamoRepository prestamoRepository,
            PlanPagoRepository planPagoRepository,
            DescuentoNominaRepository descuentoRepository) {
        this.afiliacionRepository = afiliacionRepository;
        this.prestamoRepository = prestamoRepository;
        this.planPagoRepository = planPagoRepository;
        this.descuentoRepository = descuentoRepository;
    }

    @Transactional
    public List<DescuentoNomina> generar(String periodo) {
        YearMonth mes;
        try {
            mes = YearMonth.parse(periodo);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("El periodo debe tener formato YYYY-MM", exception);
        }
        String periodoNormalizado = mes.toString();
        LocalDateTime generadoEl = LocalDateTime.now();
        List<DescuentoNomina> generados = new ArrayList<>();

        for (AfiliacionModel afiliacion : afiliacionRepository.findByActivaTrue()) {
            Integer idEmpleado = afiliacion.getEmpleado();
            Double aporte = afiliacion.getAporteMensual();
            if (idEmpleado == null || aporte == null || aporte <= 0
                    || descuentoRepository.existsByIdEmpleadoAndPeriodoAndConceptoAndIdPrestamoIsNull(
                            idEmpleado, periodoNormalizado, CONCEPTO_APORTE)) {
                continue;
            }
            generados.add(crearDescuento(idEmpleado, periodoNormalizado, CONCEPTO_APORTE,
                    aporte, null, generadoEl));
        }

        for (Prestamo prestamo : prestamoRepository.findByEstadoAndDescuentaNominaTrue("aprobado")) {
            if (prestamo.getIdEmpleado() == null || prestamo.getId() == null
                    || descuentoRepository.existsByIdEmpleadoAndPeriodoAndIdPrestamo(
                            prestamo.getIdEmpleado(), periodoNormalizado, prestamo.getId())) {
                continue;
            }
            List<PlanPago> pagos = planPagoRepository.findByPrestamo_IdOrderByNumeroCuotaAsc(prestamo.getId());
            PlanPago pagoDelPeriodo = pagos.stream()
                    .filter(pago -> !pago.isPagada() && pago.getFechaPago() != null
                            && YearMonth.from(pago.getFechaPago()).equals(mes))
                    .findFirst()
                    .orElse(null);
            if (pagoDelPeriodo == null || pagoDelPeriodo.getCuota() == null) {
                continue;
            }
            generados.add(crearDescuento(prestamo.getIdEmpleado(), periodoNormalizado,
                    "Cuota préstamo #" + prestamo.getId(), pagoDelPeriodo.getCuota().doubleValue(),
                    prestamo.getId(), generadoEl));
        }
        return descuentoRepository.saveAll(generados);
    }

    public List<DescuentoNomina> listar(String periodo) {
        if (periodo == null || periodo.isBlank()) {
            return descuentoRepository.findAll();
        }
        try {
            return descuentoRepository.findByPeriodoOrderByIdEmpleadoAsc(YearMonth.parse(periodo).toString());
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("El periodo debe tener formato YYYY-MM", exception);
        }
    }

    private DescuentoNomina crearDescuento(
            Integer idEmpleado, String periodo, String concepto, Double monto,
            Integer idPrestamo, LocalDateTime generadoEl) {
        DescuentoNomina descuento = new DescuentoNomina();
        descuento.setIdEmpleado(idEmpleado);
        descuento.setPeriodo(periodo);
        descuento.setConcepto(concepto);
        descuento.setMonto(monto);
        descuento.setIdPrestamo(idPrestamo);
        descuento.setGeneradoEl(generadoEl);
        return descuento;
    }
}
