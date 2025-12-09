package Entity.Model;

import java.time.LocalDate;

import Entity.Model.Roles.UsuarioAuth;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "empleados")
@Data
public class Empleado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_emple_pk")
    private Integer id;

    @Column(name = "nom_emple", nullable = false)
    private String nombre;
    
    @Column(name = "apellido_emple", nullable = false)
    private String apellido;
    
    @Column(name = "fecha_naci_emple", nullable = false)
    private LocalDate fechaNacimiento; 

    @Column(name = "tel_emple", nullable = false)
    private Long telefono; 

    @Column(name = "correo_emple", nullable = false)
    private String correo;

    @Column(name = "direc_emple", nullable = false)
    private String direccion;
    
    @Column(name = "estado_emple", nullable = false) 
    private String estado; // ENUM ('activo', 'inactivo')
    
    // El enlace de autenticación: Esta tabla tiene la FK (Foreign Key)
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_auth_fk", unique = true) // El nombre de la columna en la tabla 'empleados'
    private UsuarioAuth usuarioAuth;
}

