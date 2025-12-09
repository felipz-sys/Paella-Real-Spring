package com.Proyecto.Paella.controller.Empleado.PersonaEMP;

import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.ClienteService;
import Entity.Model.Cliente;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/empleado")
public class VistaClienteController {
    
    @Autowired
    private ClienteService clienteService;
    
    @GetMapping("/usuarios/cliente/lista")
    public String listaClientes(Model model) {
        List<Cliente> clientes = clienteService.listarTodosLosClientes();
        model.addAttribute("clientes", clientes);
        return "empleado/personas/tabla-cliente";
    }
}
