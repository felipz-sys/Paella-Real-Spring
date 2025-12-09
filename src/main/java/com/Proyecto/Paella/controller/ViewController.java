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

// Controlador deshabilitado: `PublicController` gestiona las rutas públicas (/login, /registro).
// Si prefieres usar este archivo, reactiva la anotación @Controller y elimina/ajusta las rutas duplicadas en `PublicController`.
public class ViewController {

    // Inyectamos el servicio que tiene la lógica de guardar
    @Autowired
    private ClienteService clienteService;

    // ==========================================================
    // 📌 RUTA DE LOGIN (GET)
    // Spring Security busca la ruta /login por defecto.
    // ==========================================================
    @GetMapping("/login")
    public String login() {
        // Retorna el archivo HTML: src/main/resources/templates/login.html
        return "login"; 
    }

    // ==========================================================
    // 📌 RUTA DE REGISTRO - MOSTRAR FORMULARIO (GET)
    // ==========================================================
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        // Creamos una instancia vacía del DTO para que Thymeleaf la mapee
        model.addAttribute("registroDto", new RegistroClienteDTO());
        // Retorna el archivo HTML: src/main/resources/templates/registro.html
        return "registro"; 
    }

    // ==========================================================
    // 📌 RUTA DE REGISTRO - PROCESAR FORMULARIO (POST)
    // ==========================================================
    @PostMapping("/registro")
    public String procesarRegistro(
            @ModelAttribute("registroDto") RegistroClienteDTO registroDto,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        try {
            // 1. Llamar al servicio para guardar el cliente
            clienteService.guardarCliente(registroDto);

            // 2. Si es exitoso, redirigir al login con mensaje de éxito
            redirectAttributes.addFlashAttribute("exito", "¡Registro exitoso! Ya puedes iniciar sesión.");
            return "redirect:/login";
            
        } catch (IllegalStateException e) {
            // 3. Si falla (ej. correo ya existe), redirigir al registro con mensaje de error
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            // Usamos forward para mantener el DTO en la vista y mostrar el error.
            return "redirect:/registro"; 
            
        } catch (Exception e) {
            // Manejo de otros errores
            redirectAttributes.addFlashAttribute("error", "Ocurrió un error inesperado. Inténtalo de nuevo.");
            return "redirect:/registro";
        }
    }
}