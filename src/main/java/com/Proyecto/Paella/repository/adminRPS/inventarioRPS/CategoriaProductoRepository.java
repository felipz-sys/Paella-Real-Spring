package com.Proyecto.Paella.repository.adminRPS.inventarioRPS;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import Entity.Model.AdminMDL.InventarioMDL.CategoriaProducto;

/**
 * Repositorio para la entidad CategoriaProducto.
 */
@Repository
public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Integer> {
    // Puedes añadir métodos de consulta específicos aquí
}
