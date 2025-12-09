package com.Proyecto.Paella.repository.adminRPS.inventarioRPS;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import Entity.Model.AdminMDL.InventarioMDL.UnidadMedida;

/**
 * Repositorio para la entidad UnidadMedida.
 */
@Repository
public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Integer> {
    // Buscar una unidad por su nombre, útil para evitar duplicados.
    // Aunque no lo usamos en la lógica anterior, es una buena práctica.
    // Optional<UnidadMedida> findByNomUniMedi(String nomUniMedi);
}
