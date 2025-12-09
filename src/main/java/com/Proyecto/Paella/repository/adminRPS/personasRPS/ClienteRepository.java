package com.Proyecto.Paella.repository.adminRPS.personasRPS;

import org.springframework.data.jpa.repository.JpaRepository;

import Entity.Model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    // Método para buscar cliente por correo
    Cliente findByCorreo(String correo);
}
