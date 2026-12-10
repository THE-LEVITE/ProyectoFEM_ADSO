package com.sena.adso.repository;

import com.sena.adso.model.EmpleadoModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends JpaRepository<EmpleadoModel, Integer>{
    
    boolean existsByDocumento(String documento);
    boolean existsByCelular(String celular);    
    List<EmpleadoModel> findByDocumentoOrApellidosContaining(String documento, String apellido);    
    List<EmpleadoModel> findByActivoTrue();
}
