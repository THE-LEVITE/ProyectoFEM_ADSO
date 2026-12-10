package com.sena.adso.service;

import com.sena.adso.model.EmpleadoModel;
import com.sena.adso.model.Firma;
import com.sena.adso.model.Prestamo;
import com.sena.adso.repository.EmpleadoRepository;
import com.sena.adso.repository.FirmaRepository;
import com.sena.adso.repository.PrestamoRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FirmaService {

    private static final String TIPO_PRESTAMO = "prestamo";
    private static final String TIPO_ACTUALIZACION = "actualizacion_datos";
    private static final int MAX_INTENTOS = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final FirmaRepository firmaRepository;
    private final PrestamoRepository prestamoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final WhatsAppService whatsAppService;

    public FirmaService(FirmaRepository firmaRepository, PrestamoRepository prestamoRepository,
            EmpleadoRepository empleadoRepository, WhatsAppService whatsAppService) {
        this.firmaRepository = firmaRepository;
        this.prestamoRepository = prestamoRepository;
        this.empleadoRepository = empleadoRepository;
        this.whatsAppService = whatsAppService;
    }

    // ==========================================
    // MÉTODOS PARA PRÉSTAMOS (Con Twilio real)
    // ==========================================

    @Transactional
    public FirmaDemoResponse enviarOtp(Integer referenciaId, String firmante) {
        validarFirmante(firmante);
        Prestamo prestamo = prestamoRepository.findById(referenciaId)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado: " + referenciaId));

        if (!"solicitado".equalsIgnoreCase(prestamo.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden firmar préstamos en estado solicitado");
        }

        String rol = firmante.toLowerCase(Locale.ROOT);
        Firma firma = firmaRepository.findFirstByDocTipoAndReferenciaIdAndFirmanteOrderByEnviadoElDesc(TIPO_PRESTAMO, referenciaId, rol);

        if (firma != null && "firmado".equals(firma.getEstado())) {
            throw new IllegalArgumentException("Este firmante ya completó la firma");
        }
        if (firma != null && firma.getIntentos() != null && firma.getIntentos() >= MAX_INTENTOS) {
            throw new IllegalArgumentException("Se alcanzó el máximo de intentos para este firmante");
        }

        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        
        if (firma == null) {
            firma = new Firma();
            firma.setDocTipo(TIPO_PRESTAMO);
            firma.setReferenciaId(referenciaId);
            firma.setFirmante(rol);
            firma.setIntentos(0);
        }
        firma.setCodigoOtp(codigo);
        firma.setEnviadoEl(LocalDateTime.now());
        firma.setFirmadoEl(null);
        firma.setEstado("enviado");
        firmaRepository.save(firma);

        boolean enviado = false;
        String mensajeEnvio = "";
        String celularDestino = "";

        if ("empleado".equals(rol)) {
            EmpleadoModel empleado = empleadoRepository.findById(prestamo.getIdEmpleado())
                    .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado"));
            celularDestino = empleado.getCelular();
        } else {
            celularDestino = "573104367028"; // ¡CAMBIA ESTO POR TU NÚMERO DE CELULAR REAL!
        }

        if (celularDestino != null && !celularDestino.isEmpty()) {
            enviado = whatsAppService.enviarMensaje(celularDestino, "Su código de firma FEM es: " + codigo);
            mensajeEnvio = enviado ? "¡WhatsApp enviado con éxito al: " + celularDestino : "Fallo el envío. Use el código: " + codigo;
        } else {
            mensajeEnvio = "Sin celular registrado. Use el código: " + codigo;
        }

        return new FirmaDemoResponse(referenciaId, rol, codigo, enviado, mensajeEnvio, celularDestino);
    }

    @Transactional
    public VerificacionResponse verificarOtp(Integer referenciaId, String firmante, String codigoOtp) {
        validarFirmante(firmante);
        String rol = firmante.toLowerCase(Locale.ROOT);
        Firma firma = firmaRepository.findFirstByDocTipoAndReferenciaIdAndFirmanteOrderByEnviadoElDesc(TIPO_PRESTAMO, referenciaId, rol);
        
        if (firma == null) throw new IllegalArgumentException("No existe un OTP enviado para este firmante y préstamo");
        if ("firmado".equals(firma.getEstado())) {
            Prestamo prestamo = prestamoRepository.findById(referenciaId).orElseThrow();
            return new VerificacionResponse(true, firma.getEstado(), prestamo.getEstado(), "La firma ya estaba completada");
        }
        if (firma.getIntentos() != null && firma.getIntentos() >= MAX_INTENTOS) {
            firma.setEstado("bloqueado");
            firmaRepository.save(firma);
            return new VerificacionResponse(false, firma.getEstado(), null, "Se alcanzó el máximo de 3 intentos fallidos");
        }
        if (firma.getEnviadoEl() == null || !firma.getEnviadoEl().plusMinutes(10).isAfter(LocalDateTime.now())) {
            firma.setEstado("expirado");
            firmaRepository.save(firma);
            return new VerificacionResponse(false, firma.getEstado(), null, "El OTP expiró; solicita uno nuevo");
        }
        if (codigoOtp == null || !firma.getCodigoOtp().equals(codigoOtp.trim())) {
            int intentos = firma.getIntentos() == null ? 1 : firma.getIntentos() + 1;
            firma.setIntentos(intentos);
            firma.setEstado(intentos >= MAX_INTENTOS ? "bloqueado" : "enviado");
            firmaRepository.save(firma);
            return new VerificacionResponse(false, firma.getEstado(), null, intentos >= MAX_INTENTOS ? "Se alcanzó el máximo de 3 intentos" : "Código incorrecto. Intentos restantes: " + (MAX_INTENTOS - intentos));
        }

        Prestamo prestamo = prestamoRepository.findByIdForUpdate(referenciaId).orElseThrow();
        if (!"solicitado".equalsIgnoreCase(prestamo.getEstado())) throw new IllegalArgumentException("El préstamo ya no está disponible");
        
        firma.setEstado("firmado");
        firma.setFirmadoEl(LocalDateTime.now());
        firmaRepository.save(firma);

        boolean empleadoFirmo = firmaRepository.existsByDocTipoAndReferenciaIdAndFirmanteAndEstado(TIPO_PRESTAMO, referenciaId, "empleado", "firmado");
        boolean gerenteFirmo = firmaRepository.existsByDocTipoAndReferenciaIdAndFirmanteAndEstado(TIPO_PRESTAMO, referenciaId, "gerente", "firmado");
        
        if (empleadoFirmo && gerenteFirmo) prestamo.setEstado("aprobado");
        prestamoRepository.save(prestamo);

        boolean aprobado = "aprobado".equalsIgnoreCase(prestamo.getEstado());
        return new VerificacionResponse(true, firma.getEstado(), prestamo.getEstado(), aprobado ? "Ambas firmas validadas; préstamo aprobado" : "Firma validada. Falta el otro participante");
    }

    // ==========================================
    // MÉTODOS PARA ACTUALIZACIONES (Híbrido)
    // ==========================================

    @Transactional
    public Firma enviarOtpActualizacion(Integer idActualizacion, String celularEmpleado) {
        String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
        
        Firma firma = new Firma();
        firma.setDocTipo(TIPO_ACTUALIZACION);
        firma.setReferenciaId(idActualizacion);
        firma.setFirmante("empleado");
        firma.setCodigoOtp(codigo);
        firma.setEnviadoEl(LocalDateTime.now());
        firma.setEstado("enviado");
        firma.setIntentos(0);
        firmaRepository.save(firma);

        // Intentamos enviar por Twilio
        boolean enviado = whatsAppService.enviarMensaje(celularEmpleado, "Su código para actualizar datos FEM es: " + codigo);
        
        // Siempre lo imprimimos en consola por si Twilio falla
        System.out.println("==================================================");
        System.out.println("CÓDIGO OTP PARA ACTUALIZACIÓN (" + idActualizacion + "): " + codigo);
        System.out.println("==================================================");
        
        return firma;
    }

    @Transactional
    public boolean validarOtpActualizacion(Integer idActualizacion, String codigoOtp) {
        Firma firma = firmaRepository.findFirstByDocTipoAndReferenciaIdAndFirmanteOrderByEnviadoElDesc(TIPO_ACTUALIZACION, idActualizacion, "empleado");
        
        if (firma == null) throw new IllegalArgumentException("No se ha enviado un OTP para esta actualización");
        if ("firmado".equals(firma.getEstado())) return true;

        if (firma.getEnviadoEl().plusMinutes(10).isBefore(LocalDateTime.now())) {
            firma.setEstado("expirado");
            firmaRepository.save(firma);
            throw new IllegalArgumentException("El código OTP ha expirado (más de 10 minutos).");
        }
        if (!firma.getCodigoOtp().equals(codigoOtp)) {
            int intentos = firma.getIntentos() == null ? 1 : firma.getIntentos() + 1;
            firma.setIntentos(intentos);
            if (intentos >= 3) firma.setEstado("bloqueado");
            firmaRepository.save(firma);
            throw new IllegalArgumentException("Código incorrecto. Intentos: " + intentos + "/3");
        }

        firma.setEstado("firmado");
        firma.setFirmadoEl(LocalDateTime.now());
        firmaRepository.save(firma);
        return true;
    }

    private void validarFirmante(String firmante) {
        if (firmante == null || (!"empleado".equalsIgnoreCase(firmante) && !"gerente".equalsIgnoreCase(firmante))) {
            throw new IllegalArgumentException("El firmante debe ser empleado o gerente");
        }
    }

    public record FirmaDemoResponse(Integer referenciaId, String firmante, String codigoOtp, boolean enviadoReal, String mensajeEnvio, String celularDestino) {}
    public record VerificacionResponse(boolean valido, String estadoFirma, String estadoPrestamo, String mensaje) {}
}