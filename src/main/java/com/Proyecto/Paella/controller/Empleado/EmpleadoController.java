package com.Proyecto.Paella.controller.Empleado;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import com.Proyecto.Paella.service.Clientes.EventoService;
import com.Proyecto.Paella.service.Clientes.PedidoService;
import java.util.Map;
import java.util.List;


@Controller
@RequestMapping("/empleado")
public class EmpleadoController {
    
    @Autowired
    private EventoService eventoService;
    
    @Autowired
    private PedidoService pedidoService;
    
    // ======== 📌 DASHBOARD =========
    @GetMapping("/dashboard")
    public String dashboard() {
        return "empleado/dashboard-empleado";
    }
    
    // Editar perfil del empleado
    @GetMapping("/perfil")
    public String editarPerfil() {
        return "empleado/edit-perfil-empleado";
    }

    // ======== 📌 USUARIOS =========
    @GetMapping("/personas")
    public String personas() {
        return "empleado/personas/personas";
    }

    // ======== 📌 INVENTARIO =========
    @GetMapping("/inventario")
    public String inventario() {
        return "empleado/inventario/inventario";
    }

    // === PRODUCTOS ===
    @GetMapping("/inventario/producto/nuevo")
    public String nuevoProducto() {
        return "empleado/inventario/index-producto";
    }

    // === MOVIMIENTOS DE PRODUCTOS ===
    @GetMapping("/inventario/movimiento/nuevo")
    public String nuevoMovimientoProducto() {
        return "empleado/inventario/index-movimiento-producto";
    }

    // === PROVEEDORES ===
    @GetMapping("/inventario/proveedor/nuevo")
    public String nuevoProveedor() {
        return "empleado/inventario/index-proveedor";
    }
    
    // ======== 📌 PEDIDO =========
    @GetMapping("/pedido")
    public String pedido() {
        return "empleado/pedido/pedido";
    }

    // === PEDIDOS ===
    @GetMapping("/pedido/nuevo")
    public String nuevoPedido() {
        return "empleado/pedido/index-pedido";
    }

    @GetMapping("/pedido/lista")
    public String listaPedidos() {
        return "empleado/pedido/tabla-pedido";
    }

    @GetMapping("/pedido/detalle")
    public String detallePedido() {
        return "empleado/pedido/detalle-pedido";
    }

    // === EVENTOS ===
    @GetMapping("/pedido/evento/lista")
    public String listaEventos(Model model) {
        model.addAttribute("eventos", eventoService.obtenerTodosLosEventos());
        return "empleado/pedido/tabla-evento";
    }

    @GetMapping("/pedido/evento/detalle/{id}")
    public String detalleEvento(@PathVariable Integer id, Model model) {
        Map<String, Object> evento = eventoService.obtenerEventoCompleto(id);
        model.addAttribute("evento", evento);
        
        // Cargar detalles del pedido si existe
        if (evento != null && evento.get("id_pedido_evento_fk") != null) {
            Integer idPedido = ((Number) evento.get("id_pedido_evento_fk")).intValue();
            List<Map<String, Object>> detalles = pedidoService.obtenerDetallesPedido(idPedido);
            model.addAttribute("detallesPedido", detalles);
            
            // Calcular total
            Double total = 0.0;
            if (detalles != null) {
                for (Map<String, Object> detalle : detalles) {
                    Object subtotal = detalle.get("subtotal_item");
                    if (subtotal != null) {
                        total += ((Number) subtotal).doubleValue();
                    }
                }
            }
            model.addAttribute("totalPedido", total);
        }
        
        return "empleado/pedido/detalle-evento";
    }

    // === DOMICILIOS ===
    @GetMapping("/pedido/domicilio/lista")
    public String listaDomicilios(Model model) {
        model.addAttribute("domicilios", pedidoService.obtenerPedidosListosDomicilio());
        return "empleado/pedido/tabla-domicilio";
    }

    @GetMapping("/pedido/domicilio/detalle/{id}")
    public String detalleDomicilio(@PathVariable Integer id, Model model) {
        model.addAttribute("domicilio", pedidoService.obtenerDetallesDomicilio(id));
        return "empleado/pedido/detalle-domicilio";
    }

    // ======== 📌 FACTURA =========
    @GetMapping("/factura")
    public String factura() {
        return "empleado/factura/factura";
    }

    // === FACTURAS ===
    @GetMapping("/factura/lista")
    public String listaFacturas() {
        return "empleado/factura/tabla-facturas";
    }

    @GetMapping("/factura/detalle")
    public String detalleFactura() {
        return "empleado/factura/detalle-facturas";
    }

    // === FACTURAS DE DOMICILIO ===
    @GetMapping("/factura/domicilio/lista")
    public String listaFacturasDomicilio() {
        return "empleado/factura/tabla-factura-domicilio";
    }

    @GetMapping("/factura/domicilio/detalle")
    public String detalleFacturaDomicilio() {
        return "empleado/factura/detalle-factura-domicilio";
    }

    // === FACTURAS DE EVENTO ===
    @GetMapping("/factura/evento/lista")
    public String listaFacturasEvento() {
        return "empleado/factura/tabla-factura-evento";
    }

    @GetMapping("/factura/evento/detalle")
    public String detalleFacturaEvento() {
        return "empleado/factura/detalle-factura-evento";
    }
}