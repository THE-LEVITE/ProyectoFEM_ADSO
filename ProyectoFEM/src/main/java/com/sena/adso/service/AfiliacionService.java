package com.sena.adso.service;

import com.sena.adso.model.AfiliacionModel;
import com.sena.adso.repository.AfiliacionRepository;
import com.sena.adso.repository.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AfiliacionService {

    @Autowired
    private AfiliacionRepository AfiRepo;
    
    @Autowired // Faltaba la inyección aquí
    private EmpleadoRepository empleRepo;

    public Iterable<AfiliacionModel> ListarAfiliaciones() {
        return AfiRepo.findByActivaTrue();
    }

    public AfiliacionModel crearAfiliacion(AfiliacionModel afiliacion) {
        // Nueva validación: verificar si ya está afiliado
        if (AfiRepo.existsByIdEmpleado(afiliacion.getEmpleado())) {
            throw new IllegalArgumentException("El empleado ya se encuentra afiliado al fondo");
        }
        return AfiRepo.save(afiliacion);
    }

    public AfiliacionModel actualizarAfiliacion(AfiliacionModel afiliEdit, Integer id) {
        AfiliacionModel afiliExis = AfiRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe una afiliación con el ID: " + id));

        afiliExis.setEmpleado(afiliEdit.getEmpleado());
        afiliExis.setAporteMensual(afiliEdit.getAporteMensual());
        afiliExis.setFechaAfiliacion(afiliEdit.getFechaAfiliacion());
        afiliExis.setSaldoAhorro(afiliEdit.getSaldoAhorro());
        afiliExis.setActiva(afiliEdit.getActiva());
        return AfiRepo.save(afiliExis);
    }

    public AfiliacionModel inactivarAfiliacion(Integer id) {
        AfiliacionModel afiliExis = AfiRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe una afiliación con el ID: " + id));
        if (!afiliExis.getActiva()) {
            throw new IllegalArgumentException("Error: La afiliación ya está inactiva");
        }
        afiliExis.setActiva(Boolean.FALSE);
        return AfiRepo.save(afiliExis);
    }
    
    public AfiliacionModel actualizarSaldoAhorro(Integer id) { // Cambié la firma del método
        AfiliacionModel afiliExis = AfiRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe una afiliación con el ID: " + id));

        if (!afiliExis.getActiva()) {
            throw new IllegalArgumentException("Error: La afiliación está inactiva");
        }
        
        // CORRECCIÓN: El saldo es acumulativo (Saldo anterior + Aporte de este mes)
        Double saldoActual = afiliExis.getSaldoAhorro() != null ? afiliExis.getSaldoAhorro() : 0.0;
        afiliExis.setSaldoAhorro(saldoActual + afiliExis.getAporteMensual());
        
        return AfiRepo.save(afiliExis);
    }
}