package com.sena.adso.controller;

import com.sena.adso.model.DescuentoNomina;
import com.sena.adso.service.DescuentoNominaService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/nomina")
@CrossOrigin(origins = "http://localhost:3000")
public class DescuentoNominaController {

    private final DescuentoNominaService descuentoService;

    public DescuentoNominaController(DescuentoNominaService descuentoService) {
        this.descuentoService = descuentoService;
    }

    @PostMapping("/generar")
    public ResponseEntity<?> generar(@RequestBody GenerarNominaRequest request) {
        try {
            List<DescuentoNomina> descuentos = descuentoService.generar(request.periodo());
            double total = descuentos.stream().mapToDouble(DescuentoNomina::getMonto).sum();
            return ResponseEntity.ok(new NominaResponse(request.periodo(), descuentos, total));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    @GetMapping("/listar")
    public ResponseEntity<?> listar(@RequestParam(required = false) String periodo) {
        try {
            List<DescuentoNomina> descuentos = descuentoService.listar(periodo);
            double total = descuentos.stream().mapToDouble(DescuentoNomina::getMonto).sum();
            return ResponseEntity.ok(new NominaResponse(periodo, descuentos, total));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(exception.getMessage());
        }
    }

    public record GenerarNominaRequest(String periodo) {
    }

    public record NominaResponse(String periodo, List<DescuentoNomina> descuentos, double total) {
    }
}
