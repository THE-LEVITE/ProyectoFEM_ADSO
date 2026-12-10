package com.sena.adso.repository;

import com.sena.adso.model.Actualizacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActualizacionRepository extends JpaRepository<Actualizacion, Long> {

    List<Actualizacion> findByIdEmpleadoOrderByCreadaElDesc(Integer idEmpleado);
}
