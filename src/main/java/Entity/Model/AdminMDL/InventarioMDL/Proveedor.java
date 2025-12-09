package Entity.Model.AdminMDL.InventarioMDL;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "proveedores")
@Data
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_provee_pk")
    private Integer id;

    // Información Personal
    @Column(name = "nom_provee", nullable = false, length = 25)
    private String nom_provee;

    @Column(name = "apellido_provee", length = 30)
    private String apellido_provee;

    @Column(name = "fecha_naci_provee")
    private LocalDate fecha_naci_provee;

    // Información de Contacto
    @Column(name = "tel_provee", nullable = false)
    private String tel_provee;

    @Column(name = "correo_provee", nullable = false, length = 40, unique = true)
    private String correo_provee;

    @Column(name = "direc_provee", length = 50)
    private String direc_provee;

    // Estado
    @Column(name = "estado_provee", nullable = false, length = 15)
    private String estado_provee; // Puede ser "activo" o "inactivo"
}
