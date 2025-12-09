package com.Proyecto.Paella.repository.adminRPS.inventarioRPS;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import Entity.Model.AdminMDL.InventarioMDL.Producto;

/**
 * Repositorio para la entidad Producto.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    // Métodos específicos de Producto aquí si fueran necesarios
} 

