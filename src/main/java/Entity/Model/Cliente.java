package Entity.Model;

import java.time.LocalDate;

import Entity.Model.Roles.UsuarioAuth;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "clientes")
@Data
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_clien_pk")
    private Integer id;

    @Column(name = "nom_clien", nullable = false)
    private String nombre;

    @Column(name = "apellido_clien", nullable = false)
    private String apellido;

    @Column(name = "fecha_naci_cliente", nullable = false)
    private LocalDate fechaNacimiento; 

    @Column(name = "tel_cliente", nullable = false)
    private Long telefono; 

    // Mantenemos el correo aquí como dato de perfil, aunque el nombre de usuario de Auth sea la clave.
    @Column(name = "correo_clien", nullable = false)
    private String correo; 

    @Column(name = "direc_clien", nullable = false)
    private String direccion;
    
    @Column(name = "estado_clien", nullable = false) 
    private String estado; // ENUM ('activo', 'inactivo')
    
    // El enlace de autenticación: Esta tabla tiene la FK (Foreign Key)
    @OneToOne(cascade = CascadeType.ALL) // Si se crea un Cliente, se crea un Auth
    @JoinColumn(name = "id_auth_fk", unique = true, nullable = false)
    private UsuarioAuth usuarioAuth;
}