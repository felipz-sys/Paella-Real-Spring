package com.Proyecto.Paella.controller.Admin.Inventario;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.Proyecto.Paella.DTO.Producto.ProductoFormDTO;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.CategoriaProductoService;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProductoService;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProveedorService;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.UnidadMedidaService;
import Entity.Model.AdminMDL.InventarioMDL.CategoriaProducto;
import Entity.Model.AdminMDL.InventarioMDL.Producto;
import Entity.Model.AdminMDL.InventarioMDL.UnidadMedida;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/admin/inventario")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProveedorService proveedorService; // Necesario para la lista de proveedores
    
    @Autowired
    private UnidadMedidaService unidadMedidaService; // Necesario para la lista de U.M.
    
    @Autowired
    private CategoriaProductoService categoriaProductoService; // Necesario para la lista de Categorías

    /**
     * 🟢 Muestra el formulario de gestión de producto y carga las listas de FKs.
     * Mapea a la ruta /admin/inventario/nuevo
     */
    @GetMapping("/nuevo")
    public String mostrarFormularioProducto(Model model) {
        // El DTO es necesario para bindear los datos del formulario (incluidos los campos opcionales)
        model.addAttribute("productoFormDTO", new ProductoFormDTO());

        // Cargar listas necesarias para los <select> del formulario
        // Solo proveedores activos
        model.addAttribute("proveedores", proveedorService.obtenerProveedoresActivos());
        model.addAttribute("unidadesMedida", unidadMedidaService.obtenerTodos());
        model.addAttribute("categorias", categoriaProductoService.obtenerTodos());

        return "admin/inventario/index-producto"; // Plantilla correcta
    }

    /**
     * 💾 Procesa el envío del formulario para agregar un nuevo producto.
     * Mapea a la acción POST /admin/inventario/guardar
     */
    @PostMapping("/guardar")
    public String guardarProducto(@ModelAttribute ProductoFormDTO productoDto,
                                  RedirectAttributes redirectAttributes) {
        try {
            // Llama al servicio que contiene la lógica de negocio para crear el producto y sus dependencias
            productoService.guardarProductoDesdeFormulario(productoDto);

            redirectAttributes.addFlashAttribute("mensaje", "✅ Producto **" + productoDto.getNom_produ() + "** guardado exitosamente!");
            // Redirige a la tabla de productos después de guardar
            return "redirect:/admin/inventario/lista"; 
        } catch (Exception e) {
            // Manejo de errores
            redirectAttributes.addFlashAttribute("error", "❌ Error al guardar el producto: " + e.getMessage());
            // Si hay un error, redirecciona de vuelta al formulario para que el usuario pueda corregir.
            return "redirect:/admin/inventario/nuevo";
        }
    }

    /**
     * 📋 Muestra la tabla de todos los productos.
     * Mapea a la ruta /admin/inventario/lista
     */
    @GetMapping("/lista")
    public String listarProductos(Model model) {
        model.addAttribute("productos", productoService.obtenerTodos());
        return "admin/inventario/tabla-productos"; // Vista de lista de productos
    }

    /**
     * 🔧 Muestra el formulario de edición de un producto existente.
     * Mapea a la ruta /admin/inventario/producto/editar/{id}
     */
    @GetMapping("/producto/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model) {
        Producto producto = productoService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

        // Mapear la entidad a DTO para el formulario
        ProductoFormDTO productoDto = new ProductoFormDTO();
        productoDto.setNom_produ(producto.getNom_produ());
        productoDto.setCant_produ(producto.getCant_produ());
        productoDto.setPrecio_uni_produ(producto.getPrecio_uni_produ());
        productoDto.setFecha_venci_produ(producto.getFecha_venci_produ());
        productoDto.setDes_produ(producto.getDes_produ());
        productoDto.setEstado_produ(producto.getEstado_produ());
        productoDto.setId_provee_produ_fk(producto.getProveedor().getId());
        productoDto.setId_uni_medi_produ_fk(producto.getUnidadMedida().getId());
        productoDto.setId_cate_produ_fk(producto.getCategoria().getId());

        model.addAttribute("producto", producto);
        model.addAttribute("productoFormDTO", productoDto);
        // Solo proveedores activos
        model.addAttribute("proveedores", proveedorService.obtenerProveedoresActivos());
        model.addAttribute("unidadesMedida", unidadMedidaService.obtenerTodos());
        model.addAttribute("categorias", categoriaProductoService.obtenerTodos());

        return "admin/inventario/editar-producto"; // Plantilla de edición
    }

    /**
     * 💾 Actualiza un producto existente.
     * Mapea a la acción POST /admin/inventario/actualizar
     */
    @PostMapping("/actualizar")
    public String actualizarProducto(@RequestParam Integer id,
                                      @ModelAttribute ProductoFormDTO productoDto,
                                      RedirectAttributes redirectAttributes) {
        try {
            Producto producto = productoService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));

            // Actualizar campos básicos
            producto.setNom_produ(productoDto.getNom_produ());
            producto.setCant_produ(productoDto.getCant_produ());
            producto.setPrecio_uni_produ(productoDto.getPrecio_uni_produ());
            producto.setFecha_venci_produ(productoDto.getFecha_venci_produ());
            producto.setDes_produ(productoDto.getDes_produ());
            producto.setEstado_produ(productoDto.getEstado_produ());

            // Actualizar FKs
            producto.setProveedor(proveedorService.buscarPorId(productoDto.getId_provee_produ_fk())
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado")));
            producto.setUnidadMedida(unidadMedidaService.buscarPorId(productoDto.getId_uni_medi_produ_fk())
                    .orElseThrow(() -> new RuntimeException("Unidad de Medida no encontrada")));
            producto.setCategoria(categoriaProductoService.buscarPorId(productoDto.getId_cate_produ_fk())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada")));

            // Guardar cambios
            productoService.actualizar(producto);

            redirectAttributes.addFlashAttribute("mensaje", "✅ Producto **" + productoDto.getNom_produ() + "** actualizado exitosamente!");
            return "redirect:/admin/inventario/lista";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "❌ Error al actualizar el producto: " + e.getMessage());
            return "redirect:/admin/inventario/producto/editar/" + id;
        }
    }

    /**
     * 💾 Guardar nueva Unidad de Medida por AJAX
     * POST /admin/inventario/guardar-unidad
     */
    @PostMapping("/guardar-unidad")
    @ResponseBody
    public ResponseEntity<?> guardarUnidad(
            @RequestParam String nombre,
            @RequestParam String tipo) {
        try {
            UnidadMedida unidad = new UnidadMedida();
            unidad.setNom_uni_medi(nombre);
            unidad.setTipo_uni_medi(tipo);
            UnidadMedida guardada = unidadMedidaService.guardar(unidad);
            return ResponseEntity.ok(guardada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * 💾 Guardar nueva Categoría de Producto por AJAX
     * POST /admin/inventario/guardar-categoria
     */
    @PostMapping("/guardar-categoria")
    @ResponseBody
    public ResponseEntity<?> guardarCategoria(
            @RequestParam String nombre,
            @RequestParam String descripcion) {
        try {
            CategoriaProducto categoria = new CategoriaProducto();
            categoria.setNom_cate_produ(nombre);
            categoria.setDes_cate_produ(descripcion);
            CategoriaProducto guardada = categoriaProductoService.guardar(categoria);
            return ResponseEntity.ok(guardada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Eliminar unidad por AJAX con confirmación
     */
    @PostMapping("/eliminar-unidad")
    @ResponseBody
    public ResponseEntity<?> eliminarUnidad(@RequestParam Integer id) {
        try {
            unidadMedidaService.eliminarPorId(id);
            return ResponseEntity.ok().body("ok");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Eliminar categoría por AJAX con confirmación
     */
    @PostMapping("/eliminar-categoria")
    @ResponseBody
    public ResponseEntity<?> eliminarCategoria(@RequestParam Integer id) {
        try {
            categoriaProductoService.eliminarPorId(id);
            return ResponseEntity.ok().body("ok");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}