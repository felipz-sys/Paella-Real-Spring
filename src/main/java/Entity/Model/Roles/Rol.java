package Entity.Model.Roles;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "roles") // Nombre de la tabla en la base de datos
@Data
@NoArgsConstructor
public class Rol {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_role_pk")
    private Integer id; // Mapea a id_role_pk

    // Usamos 'name' en minúsculas para coincidir con la convención de la DB ('admin', 'empleado', 'cliente')
    private String name; 

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}
