package com.Proyecto.Paella.controller.Admin.Inventario;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.Proyecto.Paella.DTO.Actualizar.ActualizarProveedorDTO;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProveedorService;

import Entity.Model.AdminMDL.InventarioMDL.Proveedor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/admin/inventario/proveedor")
public class ProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    // ================== 📌 VISTAS (GET) ==================

    /**
     * Muestra el formulario para crear un nuevo proveedor.
     * Mapea a: /admin/inventario/proveedor/nuevo
     */
    @GetMapping("/nuevo")
    public String nuevoProveedor(Model model) {
        // Envia un objeto Proveedor vacío al formulario para que Thymeleaf lo use
        model.addAttribute("proveedor", new Proveedor());
        
        // Agregar fechaMaxima (hoy - 18 años) para validar edad mínima
        LocalDate fechaMaxima = LocalDate.now().minusYears(18);
        model.addAttribute("fechaMaxima", fechaMaxima.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        
        return "admin/inventario/index-proveedor"; // Tu archivo index-proveedor.html
    }

    /**
     * Muestra la lista de todos los proveedores.
     * Mapea a: /admin/inventario/proveedor/tabla
     */
    @GetMapping("/tabla")
    public String listaProveedores(Model model) {
        List<Proveedor> proveedores = proveedorService.findAll();
        model.addAttribute("proveedores", proveedores);
        return "admin/inventario/tabla-proveedor"; // Tu archivo tabla-proveedor.html
    }

    /**
     * Muestra el formulario para editar un proveedor existente.
     * Mapea a: /admin/inventario/proveedor/editar/{id}
     */
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Proveedor proveedor = proveedorService.obtenerProveedorPorId(id);
            model.addAttribute("proveedor", proveedor);
            model.addAttribute("proveedorDto", new ActualizarProveedorDTO());
            
            // Agregar fechaMaxima (hoy - 18 años) para validar edad mínima
            LocalDate fechaMaxima = LocalDate.now().minusYears(18);
            model.addAttribute("fechaMaxima", fechaMaxima.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            return "admin/inventario/editar-proveedor";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Proveedor no encontrado.");
            return "redirect:/admin/inventario/proveedor/tabla";
        }
    }

    // ================== 📌 ACCIONES (POST) ==================

    /**
     * Procesa el formulario de registro/edición.
     * Mapea a: /admin/inventario/proveedor/guardar
     */
    @PostMapping("/guardar")
    public String guardarProveedor(@ModelAttribute Proveedor proveedor, RedirectAttributes redirectAttributes) {
        try {
            proveedorService.save(proveedor);
            redirectAttributes.addFlashAttribute("mensaje", "Proveedor guardado exitosamente: " + proveedor.getNom_provee());
        } catch (IllegalStateException e) {
            // Captura el error de validación (ej: correo repetido)
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            // Si el proveedor tiene ID (es edición), regresa a la edición, sino a nuevo.
            if (proveedor.getId() != null) {
                return "redirect:/admin/inventario/proveedor/editar/" + proveedor.getId();
            }
            return "redirect:/admin/inventario/proveedor/nuevo";
        }
        return "redirect:/admin/inventario/proveedor/tabla";
    }

    /**
     * Procesa la actualización de un proveedor.
     * Mapea a: /admin/inventario/proveedor/actualizar
     */
    @PostMapping("/actualizar")
    public String actualizarProveedor(@ModelAttribute("proveedorDto") ActualizarProveedorDTO proveedorDto,
                                      RedirectAttributes redirectAttributes) {
        try {
            proveedorService.actualizarProveedor(proveedorDto);
            redirectAttributes.addFlashAttribute("mensaje", "Proveedor actualizado exitosamente.");
            return "redirect:/admin/inventario/proveedor/tabla";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar proveedor: " + e.getMessage());
            return "redirect:/admin/inventario/proveedor/tabla";
        }
    }
}
