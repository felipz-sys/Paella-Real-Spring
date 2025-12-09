package com.Proyecto.Paella.repository.adminRPS.inventarioRPS;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import Entity.Model.AdminMDL.InventarioMDL.MovimientoProducto;

@Repository
public interface MovimientoProductoRepository extends JpaRepository<MovimientoProducto, Integer> {
    // Aquí puedes añadir consultas específicas si deseas, por ahora JpaRepository es suficiente.
}
