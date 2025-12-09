package com.Proyecto.Paella.controller.Clientes;

import com.Proyecto.Paella.repository.ClientesRPS.MenuRepository;
import com.Proyecto.Paella.service.Clientes.CarritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/usuario/carrito")
public class CarritoController {
    
    @Autowired
    private CarritoService carritoService;
    
    @Autowired
    private MenuRepository menuRepository;
    
    // 🛒 MOSTRAR PÁGINA DEL CARRITO CON EL MENÚ
    @GetMapping
    public String mostrarCarrito(@RequestParam Integer idPedido, Model model) {
        try {
            // ✅ Pasar el ID del pedido
            model.addAttribute("idPedido", idPedido);
            
            // ✅ Cargar todos los menús disponibles para mostrar
            model.addAttribute("menus", menuRepository.listarMenusDisponibles());
            
            // ✅ Cargar items del carrito (inicialmente vacío)
            model.addAttribute("itemsCarrito", carritoService.obtenerItemsCarrito(idPedido));
            model.addAttribute("totalCarrito", carritoService.calcularTotalCarrito(idPedido));
            
            System.out.println("✅ Carrito cargado para pedido ID: " + idPedido);
            
            return "usuarios/index-carrito";
            
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar el carrito");
            return "redirect:/usuario/pedido/crear";
        }
    }
    
    // ➕ AGREGAR PRODUCTO AL CARRITO (AJAX)
    @PostMapping("/agregar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> agregarProducto(
            @RequestParam Integer idPedido,
            @RequestParam Integer idMenu,
            @RequestParam Integer cantidad) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            carritoService.agregarProducto(idPedido, idMenu, cantidad);
            response.put("success", true);
            response.put("message", "Producto agregado al carrito");
            response.put("totalItems", carritoService.contarItemsCarrito(idPedido));
            response.put("totalCarrito", carritoService.calcularTotalCarrito(idPedido));
            
            System.out.println("✅ Producto agregado al carrito. Pedido: " + idPedido + ", Menu: " + idMenu);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 🔄 ACTUALIZAR CANTIDAD
    @PostMapping("/actualizar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> actualizarCantidad(
            @RequestParam Integer idDetalle,
            @RequestParam Integer cantidad) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            carritoService.actualizarCantidad(idDetalle, cantidad);
            response.put("success", true);
            response.put("message", "Cantidad actualizada");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 🗑️ ELIMINAR PRODUCTO
    @PostMapping("/eliminar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> eliminarProducto(@RequestParam Integer idDetalle) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            carritoService.eliminarProducto(idDetalle);
            response.put("success", true);
            response.put("message", "Producto eliminado del carrito");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    // 📦 OBTENER ITEMS DEL CARRITO (AJAX)
    @GetMapping("/items")
    @ResponseBody
    public ResponseEntity<?> obtenerItems(@RequestParam Integer idPedido) {
        try {
            return ResponseEntity.ok(carritoService.obtenerItemsCarrito(idPedido));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
    
    // 💳 PROCEDER AL PAGO (CAMBIO: Usar GET en lugar de POST)
    @GetMapping("/proceder-pago")
    public String procederAlPago(@RequestParam Integer idPedido, RedirectAttributes redirectAttributes) {
        try {
            // Validar que el carrito tenga items
            int cantidadItems = carritoService.contarItemsCarrito(idPedido);
            
            if (cantidadItems == 0) {
                redirectAttributes.addFlashAttribute("error", "No hay productos en el carrito");
                return "redirect:/usuario/carrito?idPedido=" + idPedido;
            }
            
            System.out.println("✅ Procediendo al pago. Pedido ID: " + idPedido);
            
            // Redirigir a la página de pago/factura
            return "redirect:/usuario/factura/pagar?idPedido=" + idPedido;
            
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al proceder al pago");
            return "redirect:/usuario/carrito?idPedido=" + idPedido;
        }
    }
}