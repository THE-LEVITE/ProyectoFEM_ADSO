package com.sena.adso.controller;

import com.sena.adso.model.Prestamo;
import com.sena.adso.repository.PrestamoRepository;
import com.sena.adso.service.FirmaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/firmas")
@CrossOrigin(origins = "http://localhost:3000")
public class FirmaController {

    @Autowired
    private FirmaService firmaService;

    @Autowired
    private PrestamoRepository prestamoRepository;

    public static class OtpRequest {
        public Integer referenciaId;
        public String firmante;
    }

    public static class VerificarRequest {
        public Integer referenciaId;
        public String firmante;
        public String codigoOtp;
    }

    @GetMapping("/prestamos-pendientes")
    public ResponseEntity<?> listarPendientes() {
        try {
            List<Prestamo> pendientes = prestamoRepository.findAll().stream()
                    .filter(p -> "solicitado".equalsIgnoreCase(p.getEstado()))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(pendientes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/otp")
    public ResponseEntity<?> enviarOtp(@RequestBody OtpRequest request) {
        try {
            FirmaService.FirmaDemoResponse response = firmaService.enviarOtp(request.referenciaId, request.firmante);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verificar")
    public ResponseEntity<?> verificarOtp(@RequestBody VerificarRequest request) {
        try {
            FirmaService.VerificacionResponse response = firmaService.verificarOtp(request.referenciaId, request.firmante, request.codigoOtp);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}