package com.Proyecto.Paella.repository.adminRPS.inventarioRPS;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import Entity.Model.AdminMDL.InventarioMDL.Proveedor;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
    
}
