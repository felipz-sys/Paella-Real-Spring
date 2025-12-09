package com.Proyecto.Paella.DTO.Registro;

import java.time.LocalDate;

// NO USAMOS @Data de Lombok para asegurar compatibilidad
public class RegistroClienteDTO {
    
    // CAMPOS DE AUTENTICACIÓN (LOGIN/USUARIO)
    private String email; // Será el nombre de usuario (username)
    private String password;
    private String password_confirmation; // Para validar en el Service
    
    // CAMPOS DE PERFIL (CLIENTE)
    private String nom_clien;
    private String apellido_clien;
    private LocalDate fecha_naci_cliente;
    private Long tel_cliente;
    private String correo_clien; // ¡Este debe ser igual que 'email' si es el login!
    private String direc_clien;
    private String estado_clien; // 'Activo' o 'Inactivo'


    // --- Getters y Setters ---

    // Login Fields
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
        this.correo_clien = email; // Sincronizamos el campo de perfil con el campo de login
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword_confirmation() {
        return password_confirmation;
    }
    public void setPassword_confirmation(String password_confirmation) {
        this.password_confirmation = password_confirmation;
    }

    // Perfil Fields
    public String getNom_clien() {
        return nom_clien;
    }
    public void setNom_clien(String nom_clien) {
        this.nom_clien = nom_clien;
    }

    public String getApellido_clien() {
        return apellido_clien;
    }
    public void setApellido_clien(String apellido_clien) {
        this.apellido_clien = apellido_clien;
    }

    public LocalDate getFecha_naci_cliente() {
        return fecha_naci_cliente;
    }
    public void setFecha_naci_cliente(LocalDate fecha_naci_cliente) {
        this.fecha_naci_cliente = fecha_naci_cliente;
    }

    public Long getTel_cliente() {
        return tel_cliente;
    }
    public void setTel_cliente(Long tel_cliente) {
        this.tel_cliente = tel_cliente;
    }

    public String getCorreo_clien() {
        return correo_clien;
    }
    public void setCorreo_clien(String correo_clien) {
        this.correo_clien = correo_clien;
        // Si el perfil es actualizado, actualizamos también el email de login (opcional)
        // this.email = correo_clien; 
    }

    public String getDirec_clien() {
        return direc_clien;
    }
    public void setDirec_clien(String direc_clien) {
        this.direc_clien = direc_clien;
    }

    public String getEstado_clien() {
        return estado_clien;
    }
    public void setEstado_clien(String estado_clien) {
        this.estado_clien = estado_clien;
    }
}
