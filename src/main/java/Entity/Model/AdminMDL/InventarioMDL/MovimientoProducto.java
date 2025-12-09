package Entity.Model.AdminMDL.InventarioMDL;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import Entity.Model.Empleado;

@Entity
@Table(name = "movimientos_productos")
public class MovimientoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movi_produ_pk")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_produ_movi_produ_fk", nullable = false)
    private Producto producto;

    @ManyToOne
    @JoinColumn(name = "id_emple_movi_produ_fk", nullable = false)
    private Empleado empleado;

    @Column(name = "cant_movi_produ")
    private Integer cantidad;

    @Column(name = "tipo_movi_produ", length = 10, nullable = false)
    private String tipoMovimiento;

    @Column(name = "fecha_movi_produ", nullable = false)
    private LocalDateTime fechaMovimiento;

    @Column(name = "motivo_movi_produ", length = 20)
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
