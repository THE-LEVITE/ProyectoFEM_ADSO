package com.sena.adso.service;

import com.sena.adso.model.TipoPrestamo;
import com.sena.adso.repository.TipoPrestamoRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TipoPrestamoService {

    @Autowired
    private TipoPrestamoRepository tipoRepo;

    public List<TipoPrestamo> listarTodos() {
        return tipoRepo.findAll();
    }

    public TipoPrestamo guardar(TipoPrestamo tipo) {
        //Validacion de que el nombre no vaya vacio y que el monto sea mayor a 0
        if (tipo.getNombre() == null || tipo.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tipo de prestamo es obligatorio");
        }
        if (tipo.getMontoMax() == null || tipo.getMontoMax().doubleValue() <= 0) {
            throw new IllegalArgumentException("El monto maximo debe ser mayor a cero");
        }
        return tipoRepo.save(tipo);
    }

}
