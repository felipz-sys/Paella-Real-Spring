package com.Proyecto.Paella.repository.adminRPS.personasRPS;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import Entity.Model.Empleado;


@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
    
    // Método para buscar empleado por correo
    Empleado findByCorreo(String correo);
}