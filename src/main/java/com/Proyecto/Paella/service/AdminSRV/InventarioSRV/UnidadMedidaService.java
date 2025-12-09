package com.Proyecto.Paella.service.AdminSRV.InventarioSRV;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.UnidadMedidaRepository;

import Entity.Model.AdminMDL.InventarioMDL.UnidadMedida;

import java.util.List;
import java.util.Optional;

@Service
public class UnidadMedidaService {

    @Autowired
    private UnidadMedidaRepository unidadMedidaRepository;

    /**
     * Obtiene todas las Unidades de Medida existentes.
     * @return Lista de UnidadMedida.
     */
    public List<UnidadMedida> obtenerTodos() {
        return unidadMedidaRepository.findAll();
    }

    /**
     * Busca una Unidad de Medida por su ID.
     * @param id ID de la Unidad de Medida.
     * @return Un Optional que contiene la Unidad de Medida si existe.
     */
    public Optional<UnidadMedida> buscarPorId(Integer id) {
        return unidadMedidaRepository.findById(id);
    }

    /**
     * Guarda una nueva Unidad de Medida.
     * @param unidadMedida El objeto UnidadMedida a guardar.
     * @return La Unidad de Medida guardada.
     */
    public UnidadMedida guardar(UnidadMedida unidadMedida) {
        // Podrías añadir lógica de validación aquí si fuera necesario
        return unidadMedidaRepository.save(unidadMedida);
    }

    /**
     * Elimina una Unidad de Medida por su ID.
     * @param id ID a eliminar
     */
    public void eliminarPorId(Integer id) {
        unidadMedidaRepository.deleteById(id);
    }
}