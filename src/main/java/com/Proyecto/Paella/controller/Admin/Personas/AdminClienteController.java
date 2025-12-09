package com.Proyecto.Paella.controller.Admin.Personas;

import com.Proyecto.Paella.DTO.Actualizar.ActualizarClienteDTO;
import com.Proyecto.Paella.DTO.Registro.RegistroClienteDTO;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.ClienteService;
import Entity.Model.Cliente;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping("/personas/index-cliente")
    public String mostrarFormularioCliente(Model model) {
        model.addAttribute("clienteDto", new RegistroClienteDTO());
        model.addAttribute("hoy", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        // Fecha máxima: 18 años atrás
        model.addAttribute("fechaMaxima", LocalDate.now().minusYears(18).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        return "admin/personas/index-cliente";
    }

    @GetMapping("/personas/tabla-cliente")
    public String mostrarTablaClientesPersonas(Model model) {
        List<Cliente> clientes = clienteService.listarTodosLosClientes();
        model.addAttribute("clientes", clientes);
        return "admin/personas/tabla-cliente";
    }

    @PostMapping("/personas/cliente/guardar")
    public String guardarCliente(@ModelAttribute("clienteDto") RegistroClienteDTO clienteDto,
                                 RedirectAttributes redirectAttributes) {
        try {
            // Asegurar que el email/login esté presente y normalizado (sin espacios y en minúsculas)
            if (clienteDto.getCorreo_clien() != null && (clienteDto.getEmail() == null || clienteDto.getEmail().isEmpty())) {
                String emailNorm = clienteDto.getCorreo_clien().trim().toLowerCase();
                clienteDto.setEmail(emailNorm);
            } else if (clienteDto.getEmail() != null) {
                clienteDto.setEmail(clienteDto.getEmail().trim().toLowerCase());
            }

            String tempPass = null;
            if (clienteDto.getPassword() == null || clienteDto.getPassword().isEmpty()) {
                // Generar contraseña temporal alfanumérica segura (8 caracteres)
                String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
                java.security.SecureRandom rnd = new java.security.SecureRandom();
                StringBuilder sb = new StringBuilder(8);
                for (int i = 0; i < 8; i++) {
                    sb.append(chars.charAt(rnd.nextInt(chars.length())));
                }
                tempPass = sb.toString();
                clienteDto.setPassword(tempPass);
                clienteDto.setPassword_confirmation(tempPass);
            } else {
                // Normalizar posible entrada manual
                clienteDto.setPassword(clienteDto.getPassword().trim());
                clienteDto.setPassword_confirmation(clienteDto.getPassword());
            }

            clienteService.guardarCliente(clienteDto);

            String mensaje = "Cliente **" + clienteDto.getNom_clien() + "** registrado exitosamente.";
            if (tempPass != null) {
                mensaje += " Contraseña temporal: " + tempPass;
            }
            redirectAttributes.addFlashAttribute("mensaje", mensaje);
            return "redirect:/admin/personas/index-cliente";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar cliente: " + e.getMessage());
            return "redirect:/admin/personas/index-cliente";
        }
    }

    @GetMapping("/clientes")
    public String mostrarTablaClientes(Model model) {
        List<Cliente> clientes = clienteService.listarTodosLosClientes();
        model.addAttribute("clientes", clientes);
        return "admin/personas/tabla-cliente";
    }

    @GetMapping("/clientes/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Cliente cliente = clienteService.obtenerClientePorId(id);
            model.addAttribute("cliente", cliente);
            model.addAttribute("clienteDto", new ActualizarClienteDTO());
            model.addAttribute("fechaMaxima", LocalDate.now().minusYears(18).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            return "admin/personas/editar-cliente-admin";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Cliente no encontrado.");
            return "redirect:/admin/personas/tabla-cliente";
        }
    }

    @PostMapping("/clientes/actualizar")
    public String actualizarCliente(@ModelAttribute("clienteDto") ActualizarClienteDTO clienteDto,
                                    RedirectAttributes redirectAttributes) {
        try {
            clienteService.actualizarCliente(clienteDto);
            redirectAttributes.addFlashAttribute("mensaje", "Cliente actualizado exitosamente.");
            return "redirect:/admin/personas/tabla-cliente";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar cliente: " + e.getMessage());
            return "redirect:/admin/personas/tabla-cliente";
        }
    }

    @PostMapping("/clientes/eliminar/{id}")
    public String eliminarCliente(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.eliminarPorId(id);
            redirectAttributes.addFlashAttribute("mensaje", "Cliente eliminado correctamente.");
            return "redirect:/admin/personas/tabla-cliente";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar cliente: " + e.getMessage());
            return "redirect:/admin/personas/tabla-cliente";
        }
    }
}

