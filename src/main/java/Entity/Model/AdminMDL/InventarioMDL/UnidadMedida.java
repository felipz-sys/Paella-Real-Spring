package Entity.Model.AdminMDL.InventarioMDL;

import jakarta.persistence.*;

@Entity
@Table(name = "unidades_medidas")
public class UnidadMedida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_uni_medi_pk")
    private Integer id;

    @Column(name = "nom_uni_medi")
    private String nom_uni_medi;
    
    @Column(name = "tipo_uni_medi")
    private String tipo_uni_medi; // Peso, volumen, empaque, etc.

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNom_uni_medi() { return nom_uni_medi; }
    public void setNom_uni_medi(String nom_uni_medi) { this.nom_uni_medi = nom_uni_medi; }
    public String getTipo_uni_medi() { return tipo_uni_medi; }
    public void setTipo_uni_medi(String tipo_uni_medi) { this.tipo_uni_medi = tipo_uni_medi; }
}