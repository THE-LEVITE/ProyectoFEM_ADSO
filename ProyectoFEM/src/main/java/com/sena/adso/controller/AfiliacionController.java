package com.sena.adso.controller;

import com.sena.adso.model.AfiliacionModel;
import com.sena.adso.service.AfiliacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/afi")
public class AfiliacionController {

    @Autowired
    private AfiliacionService AfiService;

    @GetMapping(value = "/afiliaciones")
    public ResponseEntity<?> ListarAfi() {

        try {
            return ResponseEntity.ok(AfiService.ListarAfiliaciones());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/api/Crear")
    public ResponseEntity<?> CrearAfi(@RequestBody AfiliacionModel afiliacioncrear) {

        try {
            return ResponseEntity.ok(AfiService.crearAfiliacion(afiliacioncrear));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(value = "/editar/{id}")
    public ResponseEntity<?> actualizarAfili(@RequestBody AfiliacionModel afiliacioncrear,
            @PathVariable Integer id) {

        try {
            return ResponseEntity.ok(AfiService.actualizarAfiliacion(afiliacioncrear, id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(value = "/inactivar/{id}")
    public ResponseEntity<?> inactivasEmpleado(@PathVariable Integer id) {

        try {
            return ResponseEntity.ok(AfiService.inactivarAfiliacion(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PutMapping(value = "/actualizar-saldo/{id}")
    public ResponseEntity<?> actualizarSaldo(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(AfiService.actualizarSaldoAhorro(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
