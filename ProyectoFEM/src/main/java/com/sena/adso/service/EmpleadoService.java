package com.sena.adso.service;

import com.sena.adso.model.EmpleadoModel;
import com.sena.adso.repository.EmpleadoRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleRepo;

    public Iterable<EmpleadoModel> listarEmpleados() {
        return empleRepo.findByActivoTrue();
    }

    public EmpleadoModel RegistrarEmpleado(EmpleadoModel empleado) {
        if (empleRepo.existsByDocumento(empleado.getDocumento())) {
            throw new IllegalArgumentException("Error: El documento ingresado ya existe");
        }
        if (empleRepo.existsByCelular(empleado.getCelular())) {
            throw new IllegalArgumentException("Error: El celular del empleado ya existe");
        }
        if (empleado.getFecha_nacimiento().plusYears(18).isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Error: El empleado debe ser mayor de 18 años.");
        }
        return empleRepo.save(empleado);
    }

    public List<EmpleadoModel> buscarEmpleado(String busqueda) {
        List<EmpleadoModel> empleList = empleRepo.findByDocumentoOrApellidosContaining(busqueda, busqueda);
        if (empleList.isEmpty()) {
            throw new IllegalArgumentException("No se encontró empleado con los criterios de búsqueda");
        }
        return empleList;
    }

    public EmpleadoModel editarEmpleado(EmpleadoModel empleadoNuevo, Integer id) {
        EmpleadoModel empleadoExistente = empleRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe un empleado con el ID: " + id));

        if (!empleadoExistente.getDocumento().equals(empleadoNuevo.getDocumento()) 
                && empleRepo.existsByDocumento(empleadoNuevo.getDocumento())) {
            throw new IllegalArgumentException("El documento ingresado ya existe para otro empleado");
        }

        if (!empleadoExistente.getCelular().equals(empleadoNuevo.getCelular()) 
                && empleRepo.existsByCelular(empleadoNuevo.getCelular())) {
            throw new IllegalArgumentException("El celular ingresado ya existe para otro empleado");
        }

        empleadoExistente.setDocumento(empleadoNuevo.getDocumento());
        empleadoExistente.setNombres(empleadoNuevo.getNombres());
        empleadoExistente.setApellidos(empleadoNuevo.getApellidos());
        empleadoExistente.setCelular(empleadoNuevo.getCelular());
        empleadoExistente.setCorreo(empleadoNuevo.getCorreo());
        empleadoExistente.setDireccion(empleadoNuevo.getDireccion());
        empleadoExistente.setFecha_nacimiento(empleadoNuevo.getFecha_nacimiento());
        empleadoExistente.setSalario(empleadoNuevo.getSalario());
        empleadoExistente.setCargo(empleadoNuevo.getCargo());

        return empleRepo.save(empleadoExistente);
    }

    public EmpleadoModel inhabilitarEmpleado(Integer id) {
        EmpleadoModel emple = empleRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Error: No existe ningún empleado con el id " + id));
        if (!emple.getActivo()) {
            throw new IllegalArgumentException("Error: El empleado ya está inactivo");
        }
        emple.setActivo(Boolean.FALSE);
        return empleRepo.save(emple);
    }
}