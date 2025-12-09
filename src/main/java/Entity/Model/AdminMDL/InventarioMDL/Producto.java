package Entity.Model.AdminMDL.InventarioMDL;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produ_pk")
    private Integer id;

    @Column(name = "nom_produ", nullable = false, length = 50)
    private String nom_produ;
    
    @Column(name = "cant_produ", nullable = false)
    private Integer cant_produ;
    
    @Column(name = "precio_uni_produ", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio_uni_produ;
    
    @Column(name = "fecha_venci_produ", nullable = false)
    private LocalDate fecha_venci_produ;
    
    @Column(name = "des_produ", nullable = false, length = 30)
    private String des_produ;
    
    @Column(name = "estado_produ", nullable = false, length = 15)
    private String estado_produ;

    // Relaciones (Foreign Keys)
    
    @ManyToOne
    @JoinColumn(name = "id_provee_produ_fk")
    private Proveedor proveedor; // Asumimos que la entidad Proveedor existe

    @ManyToOne
    @JoinColumn(name = "id_uni_medi_produ_fk")
    private UnidadMedida unidadMedida;

    @ManyToOne
    @JoinColumn(name = "id_cate_produ_fk")
    private CategoriaProducto categoria;

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNom_produ() { return nom_produ; }
    public void setNom_produ(String nom_produ) { this.nom_produ = nom_produ; }
    public Integer getCant_produ() { return cant_produ; }
    public void setCant_produ(Integer cant_produ) { this.cant_produ = cant_produ; }
    public BigDecimal getPrecio_uni_produ() { return precio_uni_produ; }
    public void setPrecio_uni_produ(BigDecimal precio_uni_produ) { this.precio_uni_produ = precio_uni_produ; }
    public LocalDate getFecha_venci_produ() { return fecha_venci_produ; }
    public void setFecha_venci_produ(LocalDate fecha_venci_produ) { this.fecha_venci_produ = fecha_venci_produ; }
    public String getDes_produ() { return des_produ; }
    public void setDes_produ(String des_produ) { this.des_produ = des_produ; }
    public String getEstado_produ() { return estado_produ; }
    public void setEstado_produ(String estado_produ) { this.estado_produ = estado_produ; }
    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }
    public UnidadMedida getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(UnidadMedida unidadMedida) { this.unidadMedida = unidadMedida; }
    public CategoriaProducto getCategoria() { return categoria; }
    public void setCategoria(CategoriaProducto categoria) { this.categoria = categoria; }
}
