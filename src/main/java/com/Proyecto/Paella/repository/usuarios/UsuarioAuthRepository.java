package com.Proyecto.Paella.repository.usuarios;

import org.springframework.data.jpa.repository.JpaRepository;
import Entity.Model.Roles.UsuarioAuth;

public interface UsuarioAuthRepository extends JpaRepository<UsuarioAuth, Long> {
    // Método para buscar si el nombre de usuario (email) ya existe
    UsuarioAuth findByNombreUsuario(String nombreUsuario);
}
