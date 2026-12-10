package com.sena.adso.service;

import com.sena.adso.model.Actualizacion;
import com.sena.adso.model.CargoModel;
import com.sena.adso.model.EmpleadoModel;
import com.sena.adso.repository.ActualizacionRepository;
import com.sena.adso.repository.CargoRepository;
import com.sena.adso.repository.EmpleadoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActualizacionService {

    private static final Set<String> CAMPOS_PERMITIDOS = Set.of(
            "nombres", "apellidos", "documento", "celular", "correo", "direccion",
            "fecha_nacimiento", "salario", "activo", "cargo_id");

    private final ActualizacionRepository actualizacionRepository;
    private final EmpleadoRepository empleadoRepository;
    private final CargoRepository cargoRepository;
    private final FirmaService firmaService; // INYECTADO

    public ActualizacionService(ActualizacionRepository actualizacionRepository,
            EmpleadoRepository empleadoRepository, CargoRepository cargoRepository, FirmaService firmaService) {
        this.actualizacionRepository = actualizacionRepository;
        this.empleadoRepository = empleadoRepository;
        this.cargoRepository = cargoRepository;
        this.firmaService = firmaService;
    }

    @Transactional
    public Actualizacion crear(Integer idEmpleado, Map<String, Object> datosNuevos) {
        EmpleadoModel emp = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado: " + idEmpleado));
        validarDatos(datosNuevos);

        Actualizacion actualizacion = new Actualizacion();
        actualizacion.setIdEmpleado(idEmpleado);
        actualizacion.setDatosNuevos(datosNuevos);
        actualizacion.setEstado("pendiente");
        actualizacion.setCreadaEl(LocalDateTime.now());
        
        Actualizacion guardada = actualizacionRepository.save(actualizacion);
        
        // Enviamos el OTP usando el celular del empleado
        firmaService.enviarOtpActualizacion(guardada.getId().intValue(), emp.getCelular());
        
        return guardada;
    }

    public List<Actualizacion> listar(Integer idEmpleado) {
        if (idEmpleado == null) return actualizacionRepository.findAll();
        return actualizacionRepository.findByIdEmpleadoOrderByCreadaElDesc(idEmpleado);
    }

    @Transactional
    public Actualizacion resolver(Long id, String decision, String codigoOtp) { // Recibe codigoOtp
        if (!"aprobada".equalsIgnoreCase(decision) && !"rechazada".equalsIgnoreCase(decision)) {
            throw new IllegalArgumentException("La decisión debe ser aprobada o rechazada");
        }
        Actualizacion actualizacion = actualizacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Actualización no encontrada: " + id));
        if (!"pendiente".equalsIgnoreCase(actualizacion.getEstado())) {
            throw new IllegalArgumentException("La solicitud ya fue resuelta");
        }

        if ("aprobada".equalsIgnoreCase(decision)) {
            firmaService.validarOtpActualizacion(id.intValue(), codigoOtp);

            validarDatos(actualizacion.getDatosNuevos());
            EmpleadoModel empleado = empleadoRepository.findById(actualizacion.getIdEmpleado())
                    .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado"));
            aplicarDatos(empleado, actualizacion.getDatosNuevos());
            empleadoRepository.save(empleado);
            actualizacion.setEstado("aprobada");
        } else {
            actualizacion.setEstado("rechazada");
        }
        return actualizacionRepository.save(actualizacion);
    }

    private void validarDatos(Map<String, Object> datos) {
        if (datos == null || datos.isEmpty()) throw new IllegalArgumentException("Debe enviar al menos un dato");
        for (String campo : datos.keySet()) {
            if (!CAMPOS_PERMITIDOS.contains(campo)) throw new IllegalArgumentException("Campo no permitido: " + campo);
        }
    }

    private void aplicarDatos(EmpleadoModel empleado, Map<String, Object> datos) {
        datos.forEach((campo, valor) -> {
            switch (campo) {
                case "nombres" -> empleado.setNombres(texto(valor, campo));
                case "apellidos" -> empleado.setApellidos(texto(valor, campo));
                case "documento" -> empleado.setDocumento(texto(valor, campo));
                case "celular" -> empleado.setCelular(texto(valor, campo));
                case "correo" -> empleado.setCorreo(texto(valor, campo));
                case "direccion" -> empleado.setDireccion(texto(valor, campo));
                case "fecha_nacimiento" -> empleado.setFecha_nacimiento(fecha(valor));
                case "salario" -> empleado.setSalario(valor == null ? null : new BigDecimal(valor.toString()).doubleValue());
                case "activo" -> empleado.setActivo((Boolean) valor);
                case "cargo_id" -> {
                    if (valor == null) empleado.setCargo(null);
                    else {
                        Integer idCargo = new BigDecimal(valor.toString()).intValueExact();
                        CargoModel cargo = cargoRepository.findById(idCargo)
                                .orElseThrow(() -> new IllegalArgumentException("Cargo no encontrado: " + idCargo));
                        empleado.setCargo(cargo);
                    }
                }
            }
        });
    }

    private String texto(Object valor, String campo) {
        if (valor != null && !(valor instanceof String)) throw new IllegalArgumentException(campo + " debe ser texto");
        return (String) valor;
    }

    private LocalDate fecha(Object valor) {
        if (valor == null) return null;
        try { return LocalDate.parse(texto(valor, "fecha_nacimiento")); } 
        catch (DateTimeParseException e) { throw new IllegalArgumentException("Formato de fecha inválido YYYY-MM-DD"); }
    }
}