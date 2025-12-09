package com.Proyecto.Paella.controller;

 import com.Proyecto.Paella.DTO.Registro.RegistroClienteDTO;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.ClienteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controlador de registro deshabilitado: existe `PublicController` que gestiona las mismas rutas.
// Si prefieres usar este archivo, reactiva la anotación @Controller y ajusta los mappings.
public class RegistroController {

    @Autowired
    private ClienteService clienteService;

    /**
     * Muestra el formulario de registro.
     * Mapea a: GET /registro
     */
    @GetMapping
    public String mostrarFormularioRegistro(Model model) {
        // Enlaza un nuevo objeto RegistroClienteDTO al formulario
        model.addAttribute("clienteDto", new RegistroClienteDTO());
        // Devuelve el nombre de tu archivo HTML de registro
        return "registro"; // Corresponde a templates/registro.html
    }
    
    /**
     * Procesa el envío del formulario de registro de cliente.
     * Mapea a: POST /registro
     */
    @PostMapping
    public String registrarCliente(
        @ModelAttribute("clienteDto") RegistroClienteDTO clienteDto, 
        RedirectAttributes redirectAttributes) {
        
        try {
            // Llama a la lógica de negocio del servicio para guardar el cliente
            clienteService.registrarNuevoCliente(clienteDto);
            
            // Añade un mensaje de éxito para mostrar en la página de login
            redirectAttributes.addFlashAttribute("mensajeExito", "¡Registro completado! Ya puedes iniciar sesión.");
            
            // Redirige al formulario de login
            return "redirect:/login"; 
            
        } catch (IllegalStateException e) {
            // Si hay un error (ej: contraseñas no coinciden, correo ya existe)
            redirectAttributes.addFlashAttribute("mensajeError", "Error en el registro: " + e.getMessage());
            
            // Redirige de vuelta al formulario de registro (GET /registro)
            return "redirect:/registro"; 
        }
    }
}
