package com.sena.adso.repository;

import com.sena.adso.model.DescuentoNomina;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DescuentoNominaRepository extends JpaRepository<DescuentoNomina, Long> {

    List<DescuentoNomina> findByPeriodoOrderByIdEmpleadoAsc(String periodo);

    boolean existsByIdEmpleadoAndPeriodoAndConceptoAndIdPrestamoIsNull(
            Integer idEmpleado, String periodo, String concepto);

    boolean existsByIdEmpleadoAndPeriodoAndIdPrestamo(
            Integer idEmpleado, String periodo, Integer idPrestamo);
}
