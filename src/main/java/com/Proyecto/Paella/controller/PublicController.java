package com.Proyecto.Paella.controller;

import com.Proyecto.Paella.DTO.Registro.RegistroClienteDTO;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.ClienteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicController { // Este Controller maneja rutas públicas

    @Autowired
    private ClienteService clienteService;

    // Muestra el formulario GET
    @GetMapping("/registro")
    public String mostrarFormularioRegistro(Model model) {
        // Enviar un objeto vacío al Thymeleaf para que se mapeen los campos
        model.addAttribute("registroDto", new RegistroClienteDTO());
        return "registro"; // Nombre del archivo: registro.html
    }

    // Procesa el formulario POST
    @PostMapping("/registro")
    public String registrarUsuario(@ModelAttribute("registroDto") RegistroClienteDTO registroDto,
                                   RedirectAttributes redirectAttributes) {
        try {
            clienteService.registrarNuevoCliente(registroDto);
            // Mensaje de éxito y redirigir al login
            redirectAttributes.addFlashAttribute("exito", "¡Registro exitoso! Por favor, inicia sesión.");
            return "redirect:/login"; 
            
        } catch (RuntimeException e) {
            // Mensaje de error y redirigir de nuevo al registro
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/registro";
        }
    }
    // Ruta simple de login (Si la tienes en otro lado, ignora este)
    @GetMapping("/login")
    public String login() {
        return "login"; // Nombre del archivo: login.html
    }

    // Página de inicio pública
    @GetMapping("/inicio")
    public String inicio() {
        return "inicio"; // templates/inicio.html
    }
}
