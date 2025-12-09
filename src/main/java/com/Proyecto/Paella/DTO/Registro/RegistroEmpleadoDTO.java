package com.Proyecto.Paella.DTO.Registro;

import java.time.LocalDate;

// Nota: Asegúrate de que los campos coincidan exactamente con los 'name' del formulario HTML.

public class RegistroEmpleadoDTO {
    
    // Información Personal del Empleado
    private String nom_empleado;
    private String apellido_empleado;
    private LocalDate fecha_naci_empleado;
    private Long tel_empleado;
    private String correo_empleado; // ¡Este es el 'username' de acceso!
    private String direc_empleado;
    private String estado_empleado; // Ejemplo: 'Activo' o 'Inactivo'
    
    // Información de Autenticación asignada por el Admin
    private String password;
    private String rol_empleado; // Ej: "EMPLEADO", "JEFE"
    
    // --- Getters y Setters ---

    public String getNom_empleado() {
        return nom_empleado;
    }
    public void setNom_empleado(String nom_empleado) {
        this.nom_empleado = nom_empleado;
    }

    public String getApellido_empleado() {
        return apellido_empleado;
    }
    public void setApellido_empleado(String apellido_empleado) {
        this.apellido_empleado = apellido_empleado;
    }

    public LocalDate getFecha_naci_empleado() {
        return fecha_naci_empleado;
    }
    public void setFecha_naci_empleado(LocalDate fecha_naci_empleado) {
        this.fecha_naci_empleado = fecha_naci_empleado;
    }

    public Long getTel_empleado() {
        return tel_empleado;
    }
    public void setTel_empleado(Long tel_empleado) {
        this.tel_empleado = tel_empleado;
    }

    public String getCorreo_empleado() {
        return correo_empleado;
    }
    public void setCorreo_empleado(String correo_empleado) {
        this.correo_empleado = correo_empleado;
    }

    public String getDirec_empleado() {
        return direc_empleado;
    }
    public void setDirec_empleado(String direc_empleado) {
        this.direc_empleado = direc_empleado;
    }

    public String getEstado_empleado() {
        return estado_empleado;
    }
    public void setEstado_empleado(String estado_empleado) {
        this.estado_empleado = estado_empleado;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol_empleado() {
        return rol_empleado;
    }
    public void setRol_empleado(String rol_empleado) {
        this.rol_empleado = rol_empleado;
    }
}
