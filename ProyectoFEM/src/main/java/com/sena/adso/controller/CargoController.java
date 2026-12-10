package com.sena.adso.controller;

import com.sena.adso.model.CargoModel;
import com.sena.adso.repository.CargoRepository;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cargos")
@CrossOrigin(origins = "http://localhost:3000")
public class CargoController {

    private final CargoRepository cargoRepository;

    public CargoController(CargoRepository cargoRepository) {
        this.cargoRepository = cargoRepository;
    }

    @GetMapping
    public List<CargoModel> listar() {
        return cargoRepository.findAll();
    }
}
