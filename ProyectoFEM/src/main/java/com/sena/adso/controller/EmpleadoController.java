package com.sena.adso.controller;

import com.sena.adso.model.EmpleadoModel;
import com.sena.adso.service.EmpleadoService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/emple")
public class EmpleadoController {

    @Autowired
    private EmpleadoService empleSer;

    @GetMapping(value = "/empleados")
    public ResponseEntity<?> ListarEmpleados() {

        try {
            return ResponseEntity.ok(empleSer.listarEmpleados());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PostMapping(value = "/create")
    public ResponseEntity CrearEmpleado(@RequestBody EmpleadoModel empleado) {

        try {
            EmpleadoModel newEmpleado = empleSer.RegistrarEmpleado(empleado);
            return ResponseEntity.ok(newEmpleado);

        } catch (IllegalArgumentException e) {  
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }
    
    @GetMapping(value = "/busqueda")
    public ResponseEntity<?> buscarEmpleado(@RequestParam String busqueda) {
        try {
            List<EmpleadoModel> listEmple = empleSer.buscarEmpleado(busqueda);
            return ResponseEntity.ok(listEmple);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(value = "/edit/{id}")
    public ResponseEntity<?> editarEmpleado(@RequestBody EmpleadoModel empleado, @PathVariable Integer id) {

        try {
            EmpleadoModel emple = empleSer.editarEmpleado(empleado, id);
            return ResponseEntity.ok(emple);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PutMapping(value = "/inactivar/{id}")
    public ResponseEntity<?> inactivasEmpleado(@PathVariable Integer id) {
        
        try {
            EmpleadoModel empleado = empleSer.inhabilitarEmpleado(id);
            return ResponseEntity.ok(empleado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }
}
