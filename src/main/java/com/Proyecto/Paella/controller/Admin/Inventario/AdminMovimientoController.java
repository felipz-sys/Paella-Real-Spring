package com.Proyecto.Paella.controller.Admin.Inventario;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.Proyecto.Paella.DTO.Producto.MovimientoProductoDTO;
import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.MovimientoProductoRepository;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.MovimientoProductoService;
import Entity.Model.AdminMDL.InventarioMDL.MovimientoProducto;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProductoService;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.EmpleadoService;
import java.util.List;

import Entity.Model.AdminMDL.InventarioMDL.Producto;

import java.util.Optional;

@Controller
@RequestMapping("/admin/inventario/movimiento")
public class AdminMovimientoController {

    @Autowired
    private MovimientoProductoService movimientoProductoService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private MovimientoProductoRepository movimientoRepo;

    // Guarda un nuevo movimiento (mapea los campos del formulario)
    @PostMapping("/guardar")
    public String guardarMovimiento(
            @RequestParam(name = "tipo_movi_produ") String tipo,
            @RequestParam(name = "motivo_movi_produ") String motivo,
            @RequestParam(name = "fecha_movi_produ", required = false) String fecha,
            @RequestParam(name = "cant_movi_produ") Integer cantidad,
            @RequestParam(name = "id_emple_movi_produ_fk") Integer idEmpleado,
            @RequestParam(name = "id_produ_movi_produ_fk") Integer idProducto,
            RedirectAttributes ra) {
        MovimientoProductoDTO dto = new MovimientoProductoDTO();
        dto.setTipoMovimiento(tipo);
        dto.setObservacion(motivo);
        dto.setFechaMovimiento(fecha);
        dto.setCantidad(cantidad);
        dto.setId_empleado_fk(idEmpleado);
        dto.setId_producto_fk(idProducto);

        try {
            movimientoProductoService.registrarMovimiento(dto);
            ra.addFlashAttribute("mensaje", "Movimiento registrado correctamente.");
        } catch (Exception e) {
            e.printStackTrace(); // Logs a consola para debug
            System.err.println("ERROR en guardarMovimiento: " + e.getMessage());
            ra.addFlashAttribute("mensaje", "Error al registrar movimiento: " + e.getMessage());
        }
        return "redirect:/admin/inventario/movimiento/lista";
    }

    // Mostrar formulario de edición para un movimiento
    @GetMapping("/editar/{id}")
    public String editarMovimiento(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<MovimientoProducto> movimientoOpt = movimientoRepo.findById(id);
        if (movimientoOpt.isEmpty()) {
            ra.addFlashAttribute("mensaje", "Movimiento no encontrado.");
            return "redirect:/admin/inventario/movimiento/lista";
        }

        MovimientoProducto movimiento = movimientoOpt.get();

        // Listas para selects
        List<Producto> productos = productoService.obtenerProductosDisponibles();
        List<Entity.Model.Empleado> empleados = empleadoService.listarEmpleadosActivos();

        model.addAttribute("movimiento", movimiento);
        model.addAttribute("productos", productos);
        model.addAttribute("empleados", empleados);

        return "admin/inventario/editar-movimiento-producto";
    }

    // Actualiza un movimiento existente y ajusta stock (maneja cambio de producto)
    @PostMapping("/actualizar")
    public String actualizarMovimiento(
            @RequestParam(name = "id_movimiento") Integer idMovimiento,
            @RequestParam(name = "tipo_movi_produ") String tipo,
            @RequestParam(name = "motivo_movi_produ") String motivo,
            @RequestParam(name = "fecha_movi_produ", required = false) String fecha,
            @RequestParam(name = "cant_movi_produ") Integer cantidad,
            @RequestParam(name = "id_emple_movi_produ_fk") Integer idEmpleado,
            @RequestParam(name = "id_produ_movi_produ_fk") Integer idProducto,
            RedirectAttributes ra) {
        try {
            Optional<MovimientoProducto> movOpt = movimientoRepo.findById(idMovimiento);
            if (movOpt.isEmpty()) {
                ra.addFlashAttribute("mensaje", "Movimiento no encontrado.");
                return "redirect:/admin/inventario/movimiento/lista";
            }

            MovimientoProducto mov = movOpt.get();
            Producto productoAnterior = mov.getProducto();

            // Deshacer efecto del movimiento anterior sobre el stock del producto anterior
            int stockAnterior = productoAnterior.getCant_produ();
            if ("ENTRADA".equalsIgnoreCase(mov.getTipoMovimiento())) {
                stockAnterior = stockAnterior - mov.getCantidad();
            } else {
                stockAnterior = stockAnterior + mov.getCantidad();
            }
            productoAnterior.setCant_produ(stockAnterior);
            productoService.guardar(productoAnterior);

            // Obtener producto nuevo después de deshacer cambios (si es el mismo producto, reutilizar la referencia)
            Producto productoNuevo;
            if (productoAnterior.getId().equals(idProducto)) {
                productoNuevo = productoAnterior;
            } else {
                productoNuevo = productoService.buscarPorId(idProducto)
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado."));
            }

            // Aplicar efecto del nuevo movimiento sobre el producto nuevo
            int stockNuevo = productoNuevo.getCant_produ();
            if ("entrada".equalsIgnoreCase(tipo) || "ENTRADA".equalsIgnoreCase(tipo)) {
                stockNuevo = stockNuevo + cantidad;
            } else {
                if (stockNuevo < cantidad) {
                    throw new RuntimeException("Stock insuficiente para la salida en el producto seleccionado.");
                }
                stockNuevo = stockNuevo - cantidad;
            }
            productoNuevo.setCant_produ(stockNuevo);
            productoService.guardar(productoNuevo);

            // Actualizar movimiento
            mov.setProducto(productoNuevo);
            mov.setEmpleado(empleadoService.buscarPorId(idEmpleado).orElseThrow(() -> new RuntimeException("Empleado no encontrado.")));
            mov.setCantidad(cantidad);
            mov.setTipoMovimiento(tipo.toUpperCase());
            mov.setObservacion(motivo);
            if (fecha != null && !fecha.isEmpty()) {
                try {
                    java.time.LocalDate date = java.time.LocalDate.parse(fecha);
                    mov.setFechaMovimiento(date.atStartOfDay());
                } catch (Exception e) {
                    // ignorar, mantener la existente
                }
            }

            movimientoRepo.save(mov);

            ra.addFlashAttribute("mensaje", "Movimiento actualizado correctamente.");
        } catch (Exception e) {
            e.printStackTrace(); // Logs a consola para debug
            System.err.println("ERROR en actualizarMovimiento: " + e.getMessage());
            ra.addFlashAttribute("mensaje", "Error al actualizar movimiento: " + e.getMessage());
        }
        return "redirect:/admin/inventario/movimiento/lista";
    }
}
