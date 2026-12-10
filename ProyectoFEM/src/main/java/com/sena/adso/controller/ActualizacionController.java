package com.sena.adso.controller;

import com.sena.adso.model.Actualizacion;
import com.sena.adso.service.ActualizacionService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/actualizaciones")
@CrossOrigin(origins = "http://localhost:3000")
public class ActualizacionController {

    private final ActualizacionService actualizacionService;

    public ActualizacionController(ActualizacionService actualizacionService) {
        this.actualizacionService = actualizacionService;
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody SolicitudActualizacion request) {
        try {
            return ResponseEntity.ok(actualizacionService.crear(request.idEmpleado(), request.datosNuevos()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestParam(required = false) Integer idEmpleado) {
        return ResponseEntity.ok(actualizacionService.listar(idEmpleado));
    }

    @PutMapping("/{id}/resolver")
    public ResponseEntity<?> resolver(@PathVariable Long id, @RequestBody DecisionRequest request) {
        try {
            return ResponseEntity.ok(actualizacionService.resolver(id, request.decision(), request.codigoOtp()));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    public record SolicitudActualizacion(Integer idEmpleado, Map<String, Object> datosNuevos) {}
    public record DecisionRequest(String decision, String codigoOtp) {}
}