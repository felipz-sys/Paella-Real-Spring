package com.Proyecto.Paella.DTO.Actualizar;

import java.time.LocalDate;

public class ActualizarProveedorDTO {
    
    private Integer id;
    private String nom_provee;
    private String apellido_provee;
    private LocalDate fecha_naci_provee;
    private String tel_provee;
    private String correo_provee;
    private String direc_provee;
    private String estado_provee;

    // Constructores
    public ActualizarProveedorDTO() {
    }

    public ActualizarProveedorDTO(Integer id, String nom_provee, String apellido_provee, 
                                   LocalDate fecha_naci_provee, String tel_provee, 
                                   String correo_provee, String direc_provee, String estado_provee) {
        this.id = id;
        this.nom_provee = nom_provee;
        this.apellido_provee = apellido_provee;
        this.fecha_naci_provee = fecha_naci_provee;
        this.tel_provee = tel_provee;
        this.correo_provee = correo_provee;
        this.direc_provee = direc_provee;
        this.estado_provee = estado_provee;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom_provee() {
        return nom_provee;
    }

    public void setNom_provee(String nom_provee) {
        this.nom_provee = nom_provee;
    }

    public String getApellido_provee() {
        return apellido_provee;
    }

    public void setApellido_provee(String apellido_provee) {
        this.apellido_provee = apellido_provee;
    }

    public LocalDate getFecha_naci_provee() {
        return fecha_naci_provee;
    }

    public void setFecha_naci_provee(LocalDate fecha_naci_provee) {
        this.fecha_naci_provee = fecha_naci_provee;
    }

    public String getTel_provee() {
        return tel_provee;
    }

    public void setTel_provee(String tel_provee) {
        this.tel_provee = tel_provee;
    }

    public String getCorreo_provee() {
        return correo_provee;
    }

    public void setCorreo_provee(String correo_provee) {
        this.correo_provee = correo_provee;
    }

    public String getDirec_provee() {
        return direc_provee;
    }

    public void setDirec_provee(String direc_provee) {
        this.direc_provee = direc_provee;
    }

    public String getEstado_provee() {
        return estado_provee;
    }

    public void setEstado_provee(String estado_provee) {
        this.estado_provee = estado_provee;
    }
}
