package com.Proyecto.Paella.controller.Empleado.InventarioEMP;

import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProductoService;

import Entity.Model.AdminMDL.InventarioMDL.Producto;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/empleado")
public class VistaProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @GetMapping("/inventario/producto/lista")
    public String listaProductos(Model model) {
        List<Producto> productos = productoService.obtenerProductosDisponibles();
        model.addAttribute("productos", productos);
        return "empleado/inventario/tabla-productos";
    }
}
