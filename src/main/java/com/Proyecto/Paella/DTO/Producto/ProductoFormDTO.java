package com.Proyecto.Paella.DTO.Producto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO para manejar todos los datos del formulario de Producto, incluyendo
 * la creación opcional de nuevas Unidades de Medida y Categorías.
 */
public class ProductoFormDTO {

    // Campos directos del Producto (Vienen del formulario principal)
    private String nom_produ;
    private Integer cant_produ;
    private BigDecimal precio_uni_produ;
    private LocalDate fecha_venci_produ;
    private String des_produ;
    private String estado_produ;

    // IDs de las FK (Si el usuario selecciona una existente)
    private Integer id_provee_produ_fk; // Proveedor
    private Integer id_uni_medi_produ_fk; // Unidad de Medida
    private Integer id_cate_produ_fk; // Categoría

    // Campos para NUEVA Unidad de Medida (Si el usuario crea una nueva)
    private String nueva_unidad_nombre;
    private String nueva_unidad_tipo;

    // Campos para NUEVA Categoría (Si el usuario crea una nueva)
    private String nueva_categoria_nombre;
    private String nueva_categoria_descripcion;

    // ⬇️ Getters y Setters ⬇️

    public String getNom_produ() {
        return nom_produ;
    }

    public void setNom_produ(String nom_produ) {
        this.nom_produ = nom_produ;
    }

    public Integer getCant_produ() {
        return cant_produ;
    }

    public void setCant_produ(Integer cant_produ) {
        this.cant_produ = cant_produ;
    }

    public BigDecimal getPrecio_uni_produ() {
        return precio_uni_produ;
    }

    public void setPrecio_uni_produ(BigDecimal precio_uni_produ) {
        this.precio_uni_produ = precio_uni_produ;
    }

    public LocalDate getFecha_venci_produ() {
        return fecha_venci_produ;
    }

    public void setFecha_venci_produ(LocalDate fecha_venci_produ) {
        this.fecha_venci_produ = fecha_venci_produ;
    }

    public String getDes_produ() {
        return des_produ;
    }

    public void setDes_produ(String des_produ) {
        this.des_produ = des_produ;
    }

    public String getEstado_produ() {
        return estado_produ;
    }

    public void setEstado_produ(String estado_produ) {
        this.estado_produ = estado_produ;
    }

    public Integer getId_provee_produ_fk() {
        return id_provee_produ_fk;
    }

    public void setId_provee_produ_fk(Integer id_provee_produ_fk) {
        this.id_provee_produ_fk = id_provee_produ_fk;
    }

    public Integer getId_uni_medi_produ_fk() {
        return id_uni_medi_produ_fk;
    }

    public void setId_uni_medi_produ_fk(Integer id_uni_medi_produ_fk) {
        this.id_uni_medi_produ_fk = id_uni_medi_produ_fk;
    }

    public Integer getId_cate_produ_fk() {
        return id_cate_produ_fk;
    }

    public void setId_cate_produ_fk(Integer id_cate_produ_fk) {
        this.id_cate_produ_fk = id_cate_produ_fk;
    }

    public String getNueva_unidad_nombre() {
        return nueva_unidad_nombre;
    }

    public void setNueva_unidad_nombre(String nueva_unidad_nombre) {
        this.nueva_unidad_nombre = nueva_unidad_nombre;
    }

    public String getNueva_unidad_tipo() {
        return nueva_unidad_tipo;
    }

    public void setNueva_unidad_tipo(String nueva_unidad_tipo) {
        this.nueva_unidad_tipo = nueva_unidad_tipo;
    }

    public String getNueva_categoria_nombre() {
        return nueva_categoria_nombre;
    }

    public void setNueva_categoria_nombre(String nueva_categoria_nombre) {
        this.nueva_categoria_nombre = nueva_categoria_nombre;
    }

    public String getNueva_categoria_descripcion() {
        return nueva_categoria_descripcion;
    }

    public void setNueva_categoria_descripcion(String nueva_categoria_descripcion) {
        this.nueva_categoria_descripcion = nueva_categoria_descripcion;
    }
}
