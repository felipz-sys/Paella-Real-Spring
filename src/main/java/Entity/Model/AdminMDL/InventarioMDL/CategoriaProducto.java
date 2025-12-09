package Entity.Model.AdminMDL.InventarioMDL;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias_productos")
public class CategoriaProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cate_produ_pk")
    private Integer id;

    @Column(name = "nom_cate")
    private String nom_cate_produ;
    
    @Column(name = "des_cate")
    private String des_cate_produ;

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNom_cate_produ() { return nom_cate_produ; }
    public void setNom_cate_produ(String nom_cate_produ) { this.nom_cate_produ = nom_cate_produ; }
    public String getDes_cate_produ() { return des_cate_produ; }
    public void setDes_cate_produ(String des_cate_produ) { this.des_cate_produ = des_cate_produ; }
}
