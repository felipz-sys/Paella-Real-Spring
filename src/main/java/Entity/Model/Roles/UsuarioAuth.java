package Entity.Model.Roles;

import Entity.Model.Cliente;
import Entity.Model.Empleado;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios_auth")
@Data
@NoArgsConstructor
public class UsuarioAuth {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auth_pk")
    private Long id;

    @Column(name = "nombre_usuario", unique = true, nullable = false)
    private String nombreUsuario;

    @Column(name = "contrasena_hash", nullable = false)
    private String contrasena; 

    @Column(name = "activo", columnDefinition = "TINYINT(1) DEFAULT 1")
    private boolean activo = true; 
    
    @ManyToOne(fetch = FetchType.EAGER) // Un usuario tiene UN rol
    @JoinColumn(name = "id_role_fk", nullable = false)
    private Rol rol;

    // Relaciones OneToOne para el perfil (lo definiremos en C y D)
    @OneToOne(mappedBy = "usuarioAuth", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Empleado empleado;
    
    @OneToOne(mappedBy = "usuarioAuth", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Cliente cliente;

    public boolean isPresent() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isPresent'");
    }
}
