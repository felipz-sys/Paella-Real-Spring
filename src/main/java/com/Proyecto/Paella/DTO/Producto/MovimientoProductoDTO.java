package com.Proyecto.Paella.DTO.Producto;

// No se necesitan imports complejos, solo tipos de datos básicos

/**
 * DTO utilizado para recibir los datos del formulario de registro de movimiento.
 */
public class MovimientoProductoDTO {
    private Integer idMovimiento;
    
    // IDs seleccionados por el usuario
    private Integer id_producto_fk;
    private Integer id_empleado_fk;

    // Datos del movimiento
    private Integer cantidad;
    private String tipoMovimiento; // ENTRADA o SALIDA
    private String fechaMovimiento; // yyyy-MM-dd opcional
    private String observacion;

    // Getters y Setters
    public Integer getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(Integer idMovimiento) { this.idMovimiento = idMovimiento; }
    public Integer getId_producto_fk() { return id_producto_fk; }
    public void setId_producto_fk(Integer id_producto_fk) { this.id_producto_fk = id_producto_fk; }
    public Integer getId_empleado_fk() { return id_empleado_fk; }
    public void setId_empleado_fk(Integer id_empleado_fk) { this.id_empleado_fk = id_empleado_fk; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public String getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(String fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
