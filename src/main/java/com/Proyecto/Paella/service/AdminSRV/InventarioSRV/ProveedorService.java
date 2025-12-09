package com.Proyecto.Paella.service.AdminSRV.InventarioSRV;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.ProveedorRepository;

import Entity.Model.AdminMDL.InventarioMDL.Proveedor;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorService {

    @Autowired
    private ProveedorRepository proveedorRepository;

    /**
     * 📌 1. Guardar o Actualizar un Proveedor
     */
    public Proveedor save(Proveedor proveedor) {
        // En un escenario real, aquí podrías agregar validaciones más complejas (ej: formato de email, teléfono).
        // La BD valida la unicidad del correo a través de la constraint UNIQUE
        return proveedorRepository.save(proveedor);
    }

    /**
     * 📌 2. Obtener todos los Proveedores
     */
    public List<Proveedor> findAll() {
        return proveedorRepository.findAll();
    }

    /**
     * 📌 3. Obtener Proveedor por ID
     */
    public Optional<Proveedor> findById(Integer id) {
        return proveedorRepository.findById(id);
    }

    /**
     * 📌 3.1 Obtener Proveedor por ID (lanza excepción si no existe)
     */
    public Proveedor obtenerProveedorPorId(Integer id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + id));
    }

    /**
     * 📌 3.2 Actualizar Proveedor
     */
    public Proveedor actualizarProveedor(com.Proyecto.Paella.DTO.Actualizar.ActualizarProveedorDTO dto) {
        Proveedor proveedor = obtenerProveedorPorId(dto.getId());
        
        if (dto.getNom_provee() != null && !dto.getNom_provee().isEmpty()) {
            proveedor.setNom_provee(dto.getNom_provee());
        }
        if (dto.getApellido_provee() != null && !dto.getApellido_provee().isEmpty()) {
            proveedor.setApellido_provee(dto.getApellido_provee());
        }
        if (dto.getFecha_naci_provee() != null) {
            proveedor.setFecha_naci_provee(dto.getFecha_naci_provee());
        }
        if (dto.getTel_provee() != null && !dto.getTel_provee().isEmpty()) {
            proveedor.setTel_provee(dto.getTel_provee());
        }
        if (dto.getCorreo_provee() != null && !dto.getCorreo_provee().isEmpty()) {
            proveedor.setCorreo_provee(dto.getCorreo_provee());
        }
        if (dto.getDirec_provee() != null && !dto.getDirec_provee().isEmpty()) {
            proveedor.setDirec_provee(dto.getDirec_provee());
        }
        if (dto.getEstado_provee() != null && !dto.getEstado_provee().isEmpty()) {
            proveedor.setEstado_provee(dto.getEstado_provee());
        }
        
        return proveedorRepository.save(proveedor);
    }

    /**
     * 📌 4. Eliminar Proveedor
     */
    public void deleteById(Integer id) {
        proveedorRepository.deleteById(id);
    }

    /**
     * 📌 Alias para buscarPorId (compatibilidad)
     */
    public Optional<Proveedor> buscarPorId(Integer id_provee_produ_fk) {
        return proveedorRepository.findById(id_provee_produ_fk);
    }

    /**
     * 📌 Alias para findAll (compatibilidad)
     */
    public List<Proveedor> obtenerTodos() {
        return proveedorRepository.findAll();
    }

    /**
     * 📌 Obtener solo Proveedores Activos
     */
    public List<Proveedor> obtenerProveedoresActivos() {
        return proveedorRepository.findAll().stream()
                .filter(p -> "activo".equalsIgnoreCase(p.getEstado_provee()))
                .toList();
    }
}
