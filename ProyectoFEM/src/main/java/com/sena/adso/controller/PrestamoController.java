package com.sena.adso.controller;

import com.sena.adso.model.Prestamo;
import com.sena.adso.model.Prestamo;
import com.sena.adso.service.PdfService;
import com.sena.adso.service.PrestamoService;
import java.io.ByteArrayInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    @Autowired
    private PrestamoService prestamoService;
    
    @Autowired
    private PdfService pdfService;

    // este es para recibir el JSON de Postman
    public static class PrestamoRequest {

        public Integer idEmpleado;
        public Integer idTipo;
        public BigDecimal monto;
        public Integer plazoMeses;
        public Boolean descuentaNomina;
    }

    // Endpoint para solicitar 
    @PostMapping("/solicitar")
    public ResponseEntity<?> solicitar(@RequestBody PrestamoRequest request) {
        try {
            Prestamo prestamo = prestamoService.solicitarPrestamo(
                    request.idEmpleado, request.idTipo, request.monto, request.plazoMeses, request.descuentaNomina
            );
            return ResponseEntity.ok(prestamo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint para listar todos los préstamos
    @GetMapping("/listar")
    public ResponseEntity<?> listar() {
        List<Prestamo> lista = prestamoService.listarPrestamos();
        return ResponseEntity.ok(lista);
    }
    
    @GetMapping("/{id}/pdf")
    public ResponseEntity<?> descargarPdf(@PathVariable Integer id) {
        try {
            ByteArrayInputStream pdf = pdfService.generarPdfPrestamo(id);
            byte[] pdfBytes = pdf.readAllBytes();
            
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=prestamo_" + id + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
