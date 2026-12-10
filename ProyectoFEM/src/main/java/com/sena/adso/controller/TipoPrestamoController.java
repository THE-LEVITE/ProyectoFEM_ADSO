package com.sena.adso.controller;

import com.sena.adso.model.TipoPrestamo;
import com.sena.adso.service.TipoPrestamoService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tipos-prestamo")
public class TipoPrestamoController {

    @Autowired
    private TipoPrestamoService tipoService;

    @GetMapping
    public ResponseEntity<?> listar() {
        try {
            List<TipoPrestamo> lista = tipoService.listarTodos();
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody TipoPrestamo tipo) {
        try {
            TipoPrestamo nuevoTipo = tipoService.guardar(tipo);
            return ResponseEntity.ok(nuevoTipo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
