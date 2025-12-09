// Ruta: com.Proyecto.Paella.controller.RedireccionController.java

package com.Proyecto.Paella.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RedireccionController {

    @GetMapping("/inicio-rol")
    public String redirigirPorRol() {
        // Obtiene la información del usuario autenticado
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // Verifica si el usuario tiene el rol 'ADMIN'
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }

        // Verifica si el usuario tiene el rol 'EMPLEADO'
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLEADO"))) {
            return "redirect:/empleado/dashboard"; // Redirigir al dashboard del empleado
        }

        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            // El inicio del cliente/usuario está en /usuario/inicio
            return "redirect:/usuario/inicio"; 
        }
        
        // Para cualquier otro rol (ej: CLIENTE), o por defecto
        return "redirect:/inicio"; // O a la vista principal del cliente
    }
}
