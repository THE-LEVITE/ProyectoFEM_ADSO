package com.sena.adso.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.sena.adso.model.Firma;
import com.sena.adso.model.PlanPago;
import com.sena.adso.model.Prestamo;
import com.sena.adso.repository.FirmaRepository;
import com.sena.adso.repository.PlanPagoRepository;
import com.sena.adso.repository.PrestamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfService {

    @Autowired private PrestamoRepository prestamoRepo;
    @Autowired private PlanPagoRepository planPagoRepo;
    @Autowired private FirmaRepository firmaRepo;

    public ByteArrayInputStream generarPdfPrestamo(Integer idPrestamo) {
        Prestamo prestamo = prestamoRepo.findById(idPrestamo)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado"));
        
        // Validar que esté aprobado (RN-08)
        if (!"aprobado".equalsIgnoreCase(prestamo.getEstado())) {
            throw new IllegalArgumentException("El préstamo no está aprobado. Faltan firmas.");
        }

        List<PlanPago> plan = planPagoRepo.findByPrestamo_IdOrderByNumeroCuotaAsc(idPrestamo);
        
        // Buscar firmas en la tabla usando el repositorio (ajusta según tus métodos existentes)
        Firma firmaEmp = firmaRepo.findFirstByDocTipoAndReferenciaIdAndFirmanteOrderByEnviadoElDesc("prestamo", idPrestamo, "empleado");
        Firma firmaGer = firmaRepo.findFirstByDocTipoAndReferenciaIdAndFirmanteOrderByEnviadoElDesc("prestamo", idPrestamo, "gerente");

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Título
            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titulo = new Paragraph("PAGARÉ - FONDO DE EMPLEADOS FEM", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);
            document.add(new Paragraph(" "));

            // Datos del Préstamo
            document.add(new Paragraph("ID Préstamo: " + prestamo.getId()));
            document.add(new Paragraph("Empleado ID: " + prestamo.getIdEmpleado()));
            document.add(new Paragraph("Monto: $" + prestamo.getMonto()));
            document.add(new Paragraph("Plazo: " + prestamo.getPlazoMeses() + " meses"));
            document.add(new Paragraph("Tasa Mensual: " + prestamo.getTasa() + "%"));
            document.add(new Paragraph("Cuota Mensual: $" + prestamo.getCuotaMensual()));
            document.add(new Paragraph(" "));

            // Tabla de Amortización
            document.add(new Paragraph("PLAN DE PAGOS", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            Table table = new Table(5);
            table.setWidth(100);
            table.addCell("Cuota");
            table.addCell("Fecha");
            table.addCell("Interés");
            table.addCell("Abono Capital");
            table.addCell("Saldo");

            for (PlanPago p : plan) {
                table.addCell(String.valueOf(p.getNumeroCuota()));
                table.addCell(p.getFechaPago().toString());
                table.addCell("$" + p.getInteres());
                table.addCell("$" + p.getAbonoCapital());
                table.addCell("$" + p.getSaldo());
            }
            document.add(table);
            document.add(new Paragraph(" "));

            // Bloque de Firmas
            document.add(new Paragraph("FIRMAS DIGITALES", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(" "));
            
            if (firmaEmp != null && "firmado".equals(firmaEmp.getEstado())) {
                document.add(new Paragraph("Firma Empleado: Aprobada"));
                document.add(new Paragraph("Fecha: " + firmaEmp.getFirmadoEl()));
                document.add(new Paragraph("Código OTP: " + firmaEmp.getCodigoOtp()));
            }
            document.add(new Paragraph(" "));
            if (firmaGer != null && "firmado".equals(firmaGer.getEstado())) {
                document.add(new Paragraph("Firma Gerente: Aprobada"));
                document.add(new Paragraph("Fecha: " + firmaGer.getFirmadoEl()));
                document.add(new Paragraph("Código OTP: " + firmaGer.getCodigoOtp()));
            }

            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Error al generar el PDF", e);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}