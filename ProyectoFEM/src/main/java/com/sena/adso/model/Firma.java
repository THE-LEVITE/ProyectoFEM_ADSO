package com.sena.adso.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "firma")
public class Firma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doc_tipo", nullable = false)
    private String docTipo;

    @Column(name = "referencia_id", nullable = false)
    private Integer referenciaId;

    @Column(nullable = false)
    private String firmante;

    @Column(name = "codigo_otp", nullable = false)
    private String codigoOtp;

    @Column(name = "enviado_el")
    private LocalDateTime enviadoEl;

    @Column(name = "firmado_el")
    private LocalDateTime firmadoEl;

    private String estado;

    private Integer intentos;

    public Long getId() {
        return id;
    }

    public String getDocTipo() {
        return docTipo;
    }

    public void setDocTipo(String docTipo) {
        this.docTipo = docTipo;
    }

    public Integer getReferenciaId() {
        return referenciaId;
    }

    public void setReferenciaId(Integer referenciaId) {
        this.referenciaId = referenciaId;
    }

    public String getFirmante() {
        return firmante;
    }

    public void setFirmante(String firmante) {
        this.firmante = firmante;
    }

    public String getCodigoOtp() {
        return codigoOtp;
    }

    public void setCodigoOtp(String codigoOtp) {
        this.codigoOtp = codigoOtp;
    }

    public LocalDateTime getEnviadoEl() {
        return enviadoEl;
    }

    public void setEnviadoEl(LocalDateTime enviadoEl) {
        this.enviadoEl = enviadoEl;
    }

    public LocalDateTime getFirmadoEl() {
        return firmadoEl;
    }

    public void setFirmadoEl(LocalDateTime firmadoEl) {
        this.firmadoEl = firmadoEl;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIntentos() {
        return intentos;
    }

    public void setIntentos(Integer intentos) {
        this.intentos = intentos;
    }
}
