package com.sena.adso.repository;

import com.sena.adso.model.Prestamo;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Integer> {

    List<Prestamo> findByEstadoAndDescuentaNominaTrue(String estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prestamo p where p.id = :id")
    Optional<Prestamo> findByIdForUpdate(@Param("id") Integer id);

    @Query("SELECT COALESCE(SUM(p.cuotaMensual), 0) FROM Prestamo p " +
           "WHERE p.idEmpleado = :idEmpleado AND p.estado IN ('aprobado', 'en_pago')")
    java.math.BigDecimal sumCuotasVigentes(@Param("idEmpleado") Integer idEmpleado);
}