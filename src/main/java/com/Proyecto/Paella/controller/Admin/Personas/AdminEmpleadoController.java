package com.Proyecto.Paella.controller.Admin.Personas;

import com.Proyecto.Paella.DTO.Actualizar.ActualizarEmpleadoDTO;
import com.Proyecto.Paella.DTO.Registro.RegistroEmpleadoDTO;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.EmpleadoService;

import Entity.Model.Empleado;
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
public class AdminEmpleadoController {

    @Autowired
    private EmpleadoService empleadoService;

    @GetMapping("/personas/index-empleado")
    public String mostrarFormularioEmpleado(Model model) {
        model.addAttribute("empleadoDto", new RegistroEmpleadoDTO());
        model.addAttribute("hoy", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        // Fecha máxima: 18 años atrás
        model.addAttribute("fechaMaxima", LocalDate.now().minusYears(18).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        return "admin/personas/index-empleado";
    }

    @GetMapping("/personas/tabla-empleado")
    public String mostrarTablaEmpleadosPersonas(Model model) {
        List<Empleado> empleados = empleadoService.listarTodosLosEmpleados();
        model.addAttribute("empleados", empleados);
        return "admin/personas/tabla-empleado";
    }

    @PostMapping("/empleados/guardar")
    public String guardarEmpleado(@ModelAttribute("empleadoDto") RegistroEmpleadoDTO empleadoDto,
                                  RedirectAttributes redirectAttributes) {
        try {
            empleadoService.guardarEmpleado(empleadoDto);
            redirectAttributes.addFlashAttribute("mensaje", "Empleado " + empleadoDto.getNom_empleado() + " registrado exitosamente.");
            return "redirect:/admin/personas/index-empleado";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/personas/index-empleado";
        }
    }

    @GetMapping("/empleados/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Empleado empleado = empleadoService.obtenerEmpleadoPorId(id);
            model.addAttribute("empleado", empleado);
            model.addAttribute("empleadoDto", new ActualizarEmpleadoDTO());
            model.addAttribute("fechaMaxima", LocalDate.now().minusYears(18).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            return "admin/personas/editar-empleado-admin";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Empleado no encontrado.");
            return "redirect:/admin/personas/tabla-empleado";
        }
    }

    @PostMapping("/empleados/actualizar")
    public String actualizarEmpleado(@ModelAttribute("empleadoDto") ActualizarEmpleadoDTO empleadoDto,
                                     RedirectAttributes redirectAttributes) {
        try {
            empleadoService.actualizarEmpleado(empleadoDto);
            redirectAttributes.addFlashAttribute("mensaje", "Empleado actualizado exitosamente.");
            return "redirect:/admin/personas/tabla-empleado";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar empleado: " + e.getMessage());
            return "redirect:/admin/personas/tabla-empleado";
        }
    }

    @PostMapping("/empleados/eliminar/{id}")
    public String eliminarEmpleado(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            empleadoService.eliminarPorId(id);
            redirectAttributes.addFlashAttribute("mensaje", "Empleado eliminado correctamente.");
            return "redirect:/admin/personas/tabla-empleado";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar empleado: " + e.getMessage());
            return "redirect:/admin/personas/tabla-empleado";
        }
    }
}
