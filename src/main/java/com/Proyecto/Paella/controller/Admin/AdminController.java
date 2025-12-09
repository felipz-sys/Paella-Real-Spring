package com.Proyecto.Paella.controller.Admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Autowired;

import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.MovimientoProductoRepository;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProductoService;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.EmpleadoService;

@Controller
@RequestMapping("/admin") 
public class AdminController {
    @Autowired
    private ProductoService productoService;

    @Autowired
    private EmpleadoService empleadoService;

    @Autowired
    private MovimientoProductoRepository movimientoRepo;
    
    // --- VISTA PRINCIPAL DEL ADMINISTRADOR ---
    @GetMapping("/dashboard")
    public String mostrarDashboard() {
        return "admin/dashboard-admin"; 
    }
    
    // ==========================================================
    // GESTIÓN DE PERSONAS - ÍNDICE
    // ==========================================================
    @GetMapping("/personas")
    public String mostrarGestionUsuarios() {
        return "admin/personas/personas"; 
    }

    // ==========================================================
    // INVENTARIO - acceder desde la barra lateral (/admin/inventario)
    // ==========================================================
    @GetMapping("/inventario")
    public String mostrarInventarioAdmin() {
        return "admin/inventario/inventario";
    }

    // === MOVIMIENTOS DE PRODUCTOS (ADMIN) ===
    @GetMapping("/inventario/movimiento/nuevo")
    public String nuevoMovimientoProductoAdmin(Model model) {
        // agregar listas necesarias para el formulario (solo empleados activos)
        model.addAttribute("productos", productoService.obtenerProductosDisponibles());
        model.addAttribute("empleados", empleadoService.listarEmpleadosActivos());
        return "admin/inventario/index-movimiento-producto";
    }

    @GetMapping("/inventario/movimiento/lista")
    public String listaMovimientosProductoAdmin(Model model) {
        model.addAttribute("movimientos", movimientoRepo.findAll());
        return "admin/inventario/tabla-movimiento-producto";
    }

    // === PEDIDOS (ADMIN) ===
    @GetMapping("/pedido")
    public String pedidosAdmin() {
        return "admin/pedido/pedido";
    }

    // === FACTURAS (HISTORIAL VENTAS) ===
    @GetMapping("/factura")
    public String facturaAdmin() {
        // En el futuro: agregar modelo con filtros/fechas/ventas
        return "admin/factura/factura"; // templates/admin/factura/factura.html
    }

    
}