package com.Proyecto.Paella.controller.Empleado.InventarioEMP;

import Entity.Model.AdminMDL.InventarioMDL.MovimientoProducto;
import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.MovimientoProductoService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/empleado")
public class VistaMovimientoController {
    
    @Autowired
    private MovimientoProductoService movimientoProductoService;
    
    @GetMapping("/inventario/movimiento/lista")
    public String listaMovimientos(Model model) {
        List<MovimientoProducto> movimientos = movimientoProductoService.listarTodos();
        model.addAttribute("movimientos", movimientos);
        return "empleado/inventario/tabla-movimiento-producto";
    }
}
