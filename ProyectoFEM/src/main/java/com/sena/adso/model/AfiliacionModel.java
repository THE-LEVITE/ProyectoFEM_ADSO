package com.sena.adso.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name="afiliacion")
public class AfiliacionModel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;      
    private Integer idEmpleado;
    private Double aporteMensual;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaAfiliacion;
    private Boolean activa;
    private Double saldoAhorro; 

    public AfiliacionModel() {
    }

    public AfiliacionModel(Integer id, Integer idEmpleado, Double aporteMensual, LocalDate fechaAfiliacion, Boolean activa, Double saldoAhorro) {
        this.id = id;
        this.idEmpleado = idEmpleado;
        this.aporteMensual = aporteMensual;
        this.fechaAfiliacion = fechaAfiliacion;
        this.activa = activa;
        this.saldoAhorro = saldoAhorro;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getEmpleado() {
        return idEmpleado;
    }

    public void setEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Double getAporteMensual() {
        return aporteMensual;
    }

    public void setAporteMensual(Double aporteMensual) {
        this.aporteMensual = aporteMensual;
    }

    public LocalDate getFechaAfiliacion() {
        return fechaAfiliacion;
    }

    public void setFechaAfiliacion(LocalDate fechaAfiliacion) {
        this.fechaAfiliacion = fechaAfiliacion;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;   
    }

    public Double getSaldoAhorro() {
        return saldoAhorro;
    }

    public void setSaldoAhorro(Double saldoAhorro) {
        this.saldoAhorro = saldoAhorro;
    }

    @Override
    public String toString() {
        return "AfiliacionModel{" + "id=" + id + ", idEmpleado=" + idEmpleado + ", aporteMensual=" + aporteMensual + ", fechaAfiliacion=" + fechaAfiliacion + ", activa=" + activa + ", saldoAhorro=" + saldoAhorro + '}';
    }

    
    
}
