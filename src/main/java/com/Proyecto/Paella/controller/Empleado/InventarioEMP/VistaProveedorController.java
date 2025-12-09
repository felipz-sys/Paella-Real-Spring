package com.Proyecto.Paella.controller.Empleado.InventarioEMP;

import com.Proyecto.Paella.service.AdminSRV.InventarioSRV.ProveedorService;

import Entity.Model.AdminMDL.InventarioMDL.Proveedor;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/empleado")
public class VistaProveedorController {

    @Autowired
    private ProveedorService proveedorService;

    @GetMapping("/inventario/proveedor/tabla")
    public String listaProveedoresTabla(Model model) {
        List<Proveedor> proveedores = proveedorService.findAll();
        model.addAttribute("proveedores", proveedores);
        return "empleado/inventario/tabla-proveedor-emplado";
    }

    @GetMapping("/inventario/proveedor/lista")
    public String listaProveedoresLista(Model model) {
        return listaProveedoresTabla(model);
    }
}

