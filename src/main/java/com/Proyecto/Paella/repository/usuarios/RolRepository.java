package com.Proyecto.Paella.repository.usuarios;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import Entity.Model.Roles.Rol;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    // Método para buscar el rol por su nombre ('cliente', 'admin', etc.)
    Optional<Rol> findByName(String name);
}
