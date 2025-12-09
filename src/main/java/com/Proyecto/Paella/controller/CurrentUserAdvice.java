package com.Proyecto.Paella.controller;

import com.Proyecto.Paella.repository.usuarios.UsuarioAuthRepository;
import Entity.Model.Roles.UsuarioAuth;
import Entity.Model.Cliente;
import Entity.Model.Empleado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

@ControllerAdvice
public class CurrentUserAdvice {

    @Autowired
    private UsuarioAuthRepository usuarioAuthRepository;

    @ModelAttribute
    public void addCurrentUser(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return;

        String username = auth.getName();
        if (username == null) return;

        UsuarioAuth usuario = usuarioAuthRepository.findByNombreUsuario(username);
        if (usuario == null) return;

        // Default values
        String fullName = usuario.getNombreUsuario();
        String email = usuario.getNombreUsuario();

        // If linked Cliente exists, prefer its name and correo
        Cliente cliente = usuario.getCliente();
        if (cliente != null) {
            fullName = (cliente.getNombre() != null ? cliente.getNombre() : "") +
                       (cliente.getApellido() != null ? " " + cliente.getApellido() : "");
            email = cliente.getCorreo();
        } else {
            // If linked Empleado exists, use empleado data
            Empleado empleado = usuario.getEmpleado();
            if (empleado != null) {
                fullName = (empleado.getNombre() != null ? empleado.getNombre() : "") +
                           (empleado.getApellido() != null ? " " + empleado.getApellido() : "");
                email = empleado.getCorreo();
            }
        }

        model.addAttribute("currentUserFullName", fullName != null ? fullName.trim() : username);
        model.addAttribute("currentUserEmail", email != null ? email : username);
    }
}
