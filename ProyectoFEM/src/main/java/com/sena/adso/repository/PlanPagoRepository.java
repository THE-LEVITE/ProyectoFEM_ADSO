package com.sena.adso.repository;

import com.sena.adso.model.PlanPago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanPagoRepository extends JpaRepository<PlanPago, Integer> {

    List<PlanPago> findByPrestamo_IdOrderByNumeroCuotaAsc(Integer prestamoId);
}
