package com.Proyecto.Paella.service.AdminSRV.InventarioSRV;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.Proyecto.Paella.DTO.Producto.ProductoFormDTO;
import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.ProductoRepository;

import Entity.Model.AdminMDL.InventarioMDL.CategoriaProducto;
import Entity.Model.AdminMDL.InventarioMDL.Producto;
import Entity.Model.AdminMDL.InventarioMDL.Proveedor;
import Entity.Model.AdminMDL.InventarioMDL.UnidadMedida;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;
    
    // Servicios de dependencias
    @Autowired
    private ProveedorService proveedorService; // Asumimos que existe
    @Autowired
    private UnidadMedidaService unidadMedidaService;
    @Autowired
    private CategoriaProductoService categoriaProductoService;

    // Obtiene la lista completa de productos para la tabla
    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> obtenerProductosDisponibles() {
        List<Producto> todos = productoRepository.findAll();
        return todos.stream()
                .filter(p -> p.getEstado_produ() != null && p.getEstado_produ().equalsIgnoreCase("disponible"))
                .toList();
    }

    /**
     * Lógica transaccional para guardar el producto, manejando dependencias.
     *
     * @param dto El DTO proveniente del formulario web.
     * @throws RuntimeException Si una clave foránea (Proveedor) no se encuentra.
     */
    @Transactional
    public Producto guardarProductoDesdeFormulario(ProductoFormDTO dto) {
        Producto producto = new Producto();
        
        // 1. Manejar la Unidad de Medida (Crear nueva o usar existente)
        UnidadMedida unidad = obtenerOcrearUnidadMedida(dto);
        producto.setUnidadMedida(unidad);

        // 2. Manejar la Categoría (Crear nueva o usar existente)
        CategoriaProducto categoria = obtenerOcrearCategoria(dto);
        producto.setCategoria(categoria);
        
        // 3. Obtener el Proveedor (Debe existir)
        Optional<Proveedor> proveedorOpt = proveedorService.buscarPorId(dto.getId_provee_produ_fk());
        if (proveedorOpt.isEmpty()) {
            throw new RuntimeException("Proveedor no encontrado con ID: " + dto.getId_provee_produ_fk());
        }
        producto.setProveedor(proveedorOpt.get());

        // 4. Mapear los campos básicos del DTO a la Entidad Producto
        producto.setNom_produ(dto.getNom_produ());
        producto.setCant_produ(dto.getCant_produ());
        producto.setPrecio_uni_produ(dto.getPrecio_uni_produ());
        producto.setFecha_venci_produ(dto.getFecha_venci_produ());
        producto.setDes_produ(dto.getDes_produ());
        producto.setEstado_produ(dto.getEstado_produ());

        // 5. Guardar el Producto final
        return productoRepository.save(producto);
    }
    
    // --- Métodos Auxiliares de Lógica ---
    
    private UnidadMedida obtenerOcrearUnidadMedida(ProductoFormDTO dto) {
        // Opción A: Usar Unidad de Medida existente
        if (dto.getId_uni_medi_produ_fk() != null) {
            return unidadMedidaService.buscarPorId(dto.getId_uni_medi_produ_fk())
                    .orElseThrow(() -> new RuntimeException("Unidad de Medida existente no encontrada."));
        }
        
        // Opción B: Crear nueva Unidad de Medida
        if (dto.getNueva_unidad_nombre() != null && !dto.getNueva_unidad_nombre().isEmpty()) {
            UnidadMedida nuevaUnidad = new UnidadMedida();
            nuevaUnidad.setNom_uni_medi(dto.getNueva_unidad_nombre());
            nuevaUnidad.setTipo_uni_medi(dto.getNueva_unidad_tipo());
            return unidadMedidaService.guardar(nuevaUnidad);
        }
        
        // Si no se selecciona ninguna y no se crea una nueva (debería ser capturado por la validación HTML 'required')
        throw new RuntimeException("Debe seleccionar o crear una Unidad de Medida.");
    }

    private CategoriaProducto obtenerOcrearCategoria(ProductoFormDTO dto) {
        // Opción A: Usar Categoría existente
        if (dto.getId_cate_produ_fk() != null) {
            return categoriaProductoService.buscarPorId(dto.getId_cate_produ_fk())
                    .orElseThrow(() -> new RuntimeException("Categoría existente no encontrada."));
        }
        
        // Opción B: Crear nueva Categoría
        if (dto.getNueva_categoria_nombre() != null && !dto.getNueva_categoria_nombre().isEmpty()) {
            CategoriaProducto nuevaCategoria = new CategoriaProducto();
            nuevaCategoria.setNom_cate_produ(dto.getNueva_categoria_nombre());
            nuevaCategoria.setDes_cate_produ(dto.getNueva_categoria_descripcion());
            return categoriaProductoService.guardar(nuevaCategoria);
        }
        
        // Si no se selecciona ninguna y no se crea una nueva
        throw new RuntimeException("Debe seleccionar o crear una Categoría de Producto.");
    }
    
    // Otros métodos CRUD: buscarPorId, actualizar, eliminar, etc.
    public Optional<Producto> buscarPorId(Integer id) {
        return productoRepository.findById(id);
    }

    public Producto actualizar(Producto producto) {
        return productoRepository.save(producto);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }
}
