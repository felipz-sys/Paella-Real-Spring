package com.Proyecto.Paella.service.AdminSRV.InventarioSRV;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.CategoriaProductoRepository;

import Entity.Model.AdminMDL.InventarioMDL.CategoriaProducto;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaProductoService {

    @Autowired
    private CategoriaProductoRepository categoriaProductoRepository;

    /**
     * Obtiene todas las Categorías de Producto existentes.
     * @return Lista de CategoriaProducto.
     */
    public List<CategoriaProducto> obtenerTodos() {
        return categoriaProductoRepository.findAll();
    }

    /**
     * Busca una Categoría de Producto por su ID.
     * @param id ID de la Categoría.
     * @return Un Optional que contiene la Categoría si existe.
     */
    public Optional<CategoriaProducto> buscarPorId(Integer id) {
        return categoriaProductoRepository.findById(id);
    }

    /**
     * Guarda una nueva Categoría de Producto.
     * @param categoriaProducto El objeto CategoriaProducto a guardar.
     * @return La Categoría de Producto guardada.
     */
    public CategoriaProducto guardar(CategoriaProducto categoriaProducto) {
        // Validación básica de longitudes para evitar errores SQL por truncamiento
        if (categoriaProducto.getNom_cate_produ() == null || categoriaProducto.getNom_cate_produ().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es requerido.");
        }
        if (categoriaProducto.getNom_cate_produ().length() > 12) {
            throw new IllegalArgumentException("El nombre de la categoría no puede exceder 12 caracteres.");
        }
        if (categoriaProducto.getDes_cate_produ() != null && categoriaProducto.getDes_cate_produ().length() > 30) {
            throw new IllegalArgumentException("La descripción de la categoría no puede exceder 30 caracteres.");
        }
        return categoriaProductoRepository.save(categoriaProducto);
    }

    /**
     * Elimina una categoría por su ID.
     * @param id ID de la categoría a eliminar
     */
    public void eliminarPorId(Integer id) {
        categoriaProductoRepository.deleteById(id);
    }
}
