package com.Proyecto.Paella.controller.Admin.Inventario;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import Entity.Model.Empleado;
import Entity.Model.AdminMDL.InventarioMDL.Producto;
@Entity
@Table(name = "movimiento_producto")
public class MovimientoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Relación con el Producto involucrado
    @ManyToOne
    @JoinColumn(name = "id_producto_fk", nullable = false)
    private Producto producto;

    // Relación con el Empleado responsable
    @ManyToOne
    @JoinColumn(name = "id_empleado_fk", nullable = false)
    private Empleado empleado; // Asumo que tienes una entidad Empleado

    private Integer cantidad;

    @Column(name = "tipo_movimiento", length = 10, nullable = false)
    private String tipoMovimiento; // Por ejemplo: "ENTRADA", "SALIDA"

    @Column(name = "fecha_movimiento", nullable = false)
    private LocalDateTime fechaMovimiento = LocalDateTime.now();

    // Opcional: una breve justificación del movimiento
    private String observacion;

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public LocalDateTime getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}