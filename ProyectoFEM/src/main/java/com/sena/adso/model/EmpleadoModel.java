package com.sena.adso.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "empleado")
public class EmpleadoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String documento;
    private String nombres;
    private String apellidos;
    private String celular;
    private String correo;
    private String direccion;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fecha_nacimiento;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="cargo_id")
    private CargoModel cargo;
    
    private Double salario;
    private Boolean activo;

    public EmpleadoModel() {
    }

    public EmpleadoModel(Integer id, String documento, String nombres, String apellidos, String celular, String correo, String direccion, LocalDate fecha_nacimiento, CargoModel cargo, Double salario, Boolean activo) {
        this.id = id;
        this.documento = documento;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.celular = celular;
        this.correo = correo;
        this.direccion = direccion;
        this.fecha_nacimiento = fecha_nacimiento;
        this.cargo = cargo;
        this.salario = salario;
        this.activo = activo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFecha_nacimiento() {
        return fecha_nacimiento;
    }

    public void setFecha_nacimiento(LocalDate fecha_nacimiento) {
        this.fecha_nacimiento = fecha_nacimiento;
    }

    public CargoModel getCargo_id() {
        return cargo;
    }

    public void setCargo_id(CargoModel cargo) {
        this.cargo = cargo;
    }

    public Double getSalario() {
        return salario;
    }

    public void setSalario(Double salario) {
        this.salario = salario;
    }

    public Boolean isActivo() {
        return activo;
    }

    public CargoModel getCargo() {
        return cargo;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setCargo(CargoModel cargo) {
        this.cargo = cargo;
    }
        
    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "EmpleadoModel{" + "id=" + id + ", documento=" + documento + ", nombres=" + nombres + ", apellidos=" + apellidos + ", celular=" + celular + ", correo=" + correo + ", direccion=" + direccion + ", fecha_nacimiento=" + fecha_nacimiento + ", cargo_id=" + cargo + ", salario=" + salario + ", activo=" + activo + '}';
    }

}
