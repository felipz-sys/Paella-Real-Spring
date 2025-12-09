package com.Proyecto.Paella.controller.Clientes;

import com.Proyecto.Paella.DTO.FacturaDTO;
import com.Proyecto.Paella.service.Clientes.FacturaService;
import com.Proyecto.Paella.service.Clientes.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/usuario/factura")
public class FacturaController {
    
    @Autowired
    private FacturaService facturaService;
    
    @Autowired
    private PedidoService pedidoService;
    
    // ========================================
    // 💳 MOSTRAR PÁGINA DE PAGO
    // ========================================
    @GetMapping("/pago")
    public String mostrarPaginaPago(@RequestParam Integer idPedido, Model model) {
        try {
            System.out.println("🔵 Cargando página de pago para pedido: " + idPedido);
            
            // Obtener detalles del pedido
            Map<String, Object> pedido = pedidoService.obtenerPedidoPorId(idPedido);
            
            if (pedido == null) {
                System.out.println("❌ Pedido no encontrado");
                return "redirect:/usuario/carrito";
            }
            
            // Obtener items del pedido
            List<Map<String, Object>> items = pedidoService.obtenerItemsPedido(idPedido);
            
            if (items == null || items.isEmpty()) {
                System.out.println("❌ El pedido no tiene items");
                return "redirect:/usuario/carrito?idPedido=" + idPedido;
            }
            
            // Calcular total
            Double subtotal = items.stream()
                .mapToDouble(item -> {
                    Object subtotalObj = item.get("subtotal_detalle_pedi_menu");
                    if (subtotalObj != null) {
                        return ((Number) subtotalObj).doubleValue();
                    }
                    return 0.0;
                })
                .sum();
            
            Double costoDomicilio = 5000.0;
            Double total = subtotal + costoDomicilio;
            
            // Pasar datos a la vista
            model.addAttribute("idPedido", idPedido);
            // Pasar id del cliente asociado al pedido (importante para la factura)
            Object idClienteObj = pedido.get("id_clien_pedido_fk");
            Integer idCliente = idClienteObj == null ? null : ((Number) idClienteObj).intValue();
            model.addAttribute("idCliente", idCliente);
            model.addAttribute("itemsCarrito", items);
            model.addAttribute("totalCarrito", subtotal);
            model.addAttribute("costoDomicilio", costoDomicilio);
            model.addAttribute("totalFinal", total);
            
            System.out.println("✅ Datos del pago cargados:");
            System.out.println("   - Subtotal: $" + subtotal);
            System.out.println("   - Domicilio: $" + costoDomicilio);
            System.out.println("   - Total: $" + total);
            
            return "usuarios/index-pago-factura";
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar página de pago: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/usuario/carrito?idPedido=" + idPedido;
        }
    }
    
    // ========================================
    // 💾 PROCESAR PAGO Y CREAR FACTURA
    // ========================================
    @PostMapping("/procesar")
    public String procesarPago(
            @RequestParam Integer id_pedido_factu_fk,
            @RequestParam Integer id_clien_factu_fk,
            @RequestParam Integer id_met_pago_fk,
            @RequestParam Double total_factu,
            @RequestParam Double monto_pago,
            @RequestParam(required = false) String referencia_pago,
            @RequestParam(required = false) String nequi_telefono,
            @RequestParam(required = false) String nequi_referencia,
            @RequestParam(required = false) String tarjeta_numero,
            @RequestParam(required = false) String tarjeta_nombre,
            @RequestParam(required = false) String tarjeta_vencimiento,
            @RequestParam(required = false) String tarjeta_cvv,
            RedirectAttributes redirectAttributes) {
        
        try {
            System.out.println("═══════════════════════════════════════════");
            System.out.println("🔵 PROCESANDO PAGO");
            System.out.println("═══════════════════════════════════════════");
            System.out.println("📦 ID Pedido: " + id_pedido_factu_fk);
            System.out.println("👤 ID Cliente: " + id_clien_factu_fk);
            System.out.println("💳 Método de pago: " + id_met_pago_fk);
            System.out.println("💰 Total Factura: $" + total_factu);
            System.out.println("💵 Monto Pago: $" + monto_pago);
            
            // Validaciones básicas
            if (id_pedido_factu_fk == null || id_pedido_factu_fk <= 0) {
                System.out.println("❌ ID de pedido inválido");
                redirectAttributes.addFlashAttribute("error", "ID de pedido inválido");
                return "redirect:/usuario/inicio";
            }
            
            if (id_clien_factu_fk == null || id_clien_factu_fk <= 0) {
                System.out.println("❌ ID de cliente inválido");
                redirectAttributes.addFlashAttribute("error", "ID de cliente inválido");
                return "redirect:/usuario/inicio";
            }
            
            if (id_met_pago_fk == null || id_met_pago_fk <= 0) {
                System.out.println("❌ Método de pago no seleccionado");
                redirectAttributes.addFlashAttribute("error", "Debe seleccionar un método de pago");
                return "redirect:/usuario/factura/pago?idPedido=" + id_pedido_factu_fk;
            }
            
            if (total_factu == null || total_factu <= 0) {
                System.out.println("❌ Total de factura inválido");
                redirectAttributes.addFlashAttribute("error", "Total de factura inválido");
                return "redirect:/usuario/factura/pago?idPedido=" + id_pedido_factu_fk;
            }
            
            if (monto_pago == null || monto_pago <= 0) {
                System.out.println("❌ Monto de pago inválido");
                redirectAttributes.addFlashAttribute("error", "Monto de pago inválido");
                return "redirect:/usuario/factura/pago?idPedido=" + id_pedido_factu_fk;
            }
            
            // Crear DTO de factura
            FacturaDTO facturaDTO = new FacturaDTO();
            facturaDTO.setIdClienFactuFk(id_clien_factu_fk);
            facturaDTO.setIdPedidoFactuFk(id_pedido_factu_fk);
            facturaDTO.setTotalFactu(total_factu);
            facturaDTO.setIdMetPagoFk(id_met_pago_fk);
            facturaDTO.setMontoPago(monto_pago);
            
            // Agregar información adicional según el método de pago
            if (id_met_pago_fk == 2) { // Nequi
                facturaDTO.setNequiTelefono(nequi_telefono);
                facturaDTO.setNequiReferencia(nequi_referencia);
                System.out.println("📱 Datos Nequi:");
                System.out.println("   - Teléfono: " + nequi_telefono);
                System.out.println("   - Referencia: " + nequi_referencia);
            } else if (id_met_pago_fk == 3) { // Tarjeta
                facturaDTO.setTarjetaNumero(tarjeta_numero);
                facturaDTO.setTarjetaNombre(tarjeta_nombre);
                facturaDTO.setTarjetaVencimiento(tarjeta_vencimiento);
                facturaDTO.setTarjetaCvv(tarjeta_cvv);
                System.out.println("💳 Datos Tarjeta:");
                System.out.println("   - Titular: " + tarjeta_nombre);
                System.out.println("   - Número: " + (tarjeta_numero != null ? tarjeta_numero.replaceAll("\\d(?=\\d{4})", "*") : "N/A"));
            } else if (id_met_pago_fk == 1) { // Efectivo
                System.out.println("💵 Pago en Efectivo (contraentrega)");
                if (referencia_pago != null && !referencia_pago.isEmpty()) {
                    facturaDTO.setReferenciaPago(referencia_pago);
                }
            } else if (referencia_pago != null && !referencia_pago.isEmpty()) {
                facturaDTO.setReferenciaPago(referencia_pago);
                System.out.println("📄 Referencia: " + referencia_pago);
            }
            
            System.out.println("───────────────────────────────────────────");
            System.out.println("💾 Creando factura y pago en la base de datos...");
            
            // Crear factura y pago
            Integer idFactura = facturaService.crearFacturaConPago(facturaDTO);
            
            if (idFactura == null || idFactura <= 0) {
                System.out.println("❌ No se pudo crear la factura");
                redirectAttributes.addFlashAttribute("error", "Error al crear la factura");
                return "redirect:/usuario/factura/pago?idPedido=" + id_pedido_factu_fk;
            }
            
            System.out.println("✅ Factura creada con ID: " + idFactura);
            System.out.println("───────────────────────────────────────────");
            
            // Actualizar estado del pedido a 'listo'
            System.out.println("🔄 Actualizando estado del pedido...");
            pedidoService.actualizarEstadoPedido(id_pedido_factu_fk, "listo");
            System.out.println("✅ Estado del pedido actualizado a 'listo'");
            
            System.out.println("═══════════════════════════════════════════");
            System.out.println("🎉 PAGO PROCESADO EXITOSAMENTE");
            System.out.println("═══════════════════════════════════════════");
            
            redirectAttributes.addFlashAttribute("success", "¡Pago procesado exitosamente!");
            
            // Redirigir a ver la factura
            return "redirect:/usuario/factura/ver/" + idFactura;
            
        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println("❌ ERROR AL PROCESAR PAGO");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            System.err.println("Tipo: " + e.getClass().getName());
            System.err.println("───────────────────────────────────────────");
            System.err.println("Stack Trace:");
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");
            
            redirectAttributes.addFlashAttribute("error", "Error al procesar el pago: " + e.getMessage());
            return "redirect:/usuario/factura/pago?idPedido=" + id_pedido_factu_fk;
        }
    }
    
    // ========================================
    // 📄 VER FACTURA GENERADA
    // ========================================
    @GetMapping("/ver/{idFactura}")
    public String verFactura(@PathVariable Integer idFactura, Model model) {
        try {
            System.out.println("═══════════════════════════════════════════");
            System.out.println("🔵 CARGANDO FACTURA");
            System.out.println("═══════════════════════════════════════════");
            System.out.println("📄 ID Factura: " + idFactura);
            
            // Obtener factura completa con todos sus datos
            Map<String, Object> facturaCompleta = facturaService.obtenerFacturaCompleta(idFactura);
            
            if (facturaCompleta == null || facturaCompleta.isEmpty()) {
                System.out.println("❌ Factura no encontrada o vacía");
                return "redirect:/usuario/inicio";
            }
            
            // DEBUG: Mostrar todos los datos de la factura
            System.out.println("───────────────────────────────────────────");
            System.out.println("📊 DATOS DE LA FACTURA:");
            System.out.println("───────────────────────────────────────────");
            facturaCompleta.forEach((key, value) -> {
                System.out.println("   " + key + " = " + value);
            });
            System.out.println("───────────────────────────────────────────");
            
            // Verificar que los campos críticos existan
            if (!facturaCompleta.containsKey("id_factu_pk")) {
                System.out.println("⚠️ ADVERTENCIA: Falta 'id_factu_pk'");
            }
            if (!facturaCompleta.containsKey("total_factu")) {
                System.out.println("⚠️ ADVERTENCIA: Falta 'total_factu'");
            }
            if (!facturaCompleta.containsKey("items")) {
                System.out.println("⚠️ ADVERTENCIA: Falta 'items'");
            } else {
                List<?> items = (List<?>) facturaCompleta.get("items");
                System.out.println("📦 Items en la factura: " + (items != null ? items.size() : 0));
            }
            
            model.addAttribute("factura", facturaCompleta);
            
            System.out.println("✅ Factura cargada exitosamente");
            System.out.println("═══════════════════════════════════════════");
            
            return "usuarios/index-ver-factura";
            
        } catch (Exception e) {
            System.err.println("═══════════════════════════════════════════");
            System.err.println("❌ ERROR AL CARGAR FACTURA");
            System.err.println("═══════════════════════════════════════════");
            System.err.println("Mensaje: " + e.getMessage());
            System.err.println("Tipo: " + e.getClass().getName());
            e.printStackTrace();
            System.err.println("═══════════════════════════════════════════");
            return "redirect:/usuario/inicio";
        }
    }
    
    // ========================================
    // 🖨️ IMPRIMIR FACTURA
    // ========================================
    @GetMapping("/imprimir/{idFactura}")
    public String imprimirFactura(@PathVariable Integer idFactura, Model model) {
        try {
            System.out.println("🔵 Preparando factura para imprimir: " + idFactura);
            
            Map<String, Object> facturaCompleta = facturaService.obtenerFacturaCompleta(idFactura);
            
            if (facturaCompleta == null || facturaCompleta.isEmpty()) {
                System.out.println("❌ Factura no encontrada");
                return "redirect:/usuario/inicio";
            }
            
            model.addAttribute("factura", facturaCompleta);
            
            System.out.println("✅ Factura lista para imprimir");
            
            return "usuarios/index-imprimir-factura";
            
        } catch (Exception e) {
            System.err.println("❌ Error al preparar impresión: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/usuario/factura/ver/" + idFactura;
        }
    }
    
    // ========================================
    // 📋 MIS FACTURAS (HISTORIAL)
    // ========================================
    @GetMapping("/mis-facturas")
    public String misFacturas(@RequestParam(required = false) Integer idCliente, Model model) {
        try {
            // TODO: Obtener ID del cliente desde la sesión
            if (idCliente == null) {
                idCliente = 1; // Cliente por defecto para pruebas
            }
            
            System.out.println("🔵 Cargando facturas del cliente: " + idCliente);
            
            List<Map<String, Object>> facturas = facturaService.obtenerFacturasPorCliente(idCliente);
            
            if (facturas == null || facturas.isEmpty()) {
                System.out.println("⚠️ No se encontraron facturas para el cliente");
                model.addAttribute("mensaje", "No tienes facturas registradas");
            } else {
                System.out.println("✅ Facturas cargadas: " + facturas.size());
            }
            
            model.addAttribute("facturas", facturas);
            
            return "usuarios/index-mis-facturas";
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar facturas: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar las facturas");
            return "usuarios/inicio-usuarios";
        }
    }
    
    // ========================================
    // 🔍 API: OBTENER DETALLES DE FACTURA (JSON)
    // ========================================
    @GetMapping("/api/detalle/{idFactura}")
    @ResponseBody
    public Map<String, Object> obtenerDetalleFactura(@PathVariable Integer idFactura) {
        try {
            System.out.println("🔵 API: Obteniendo detalles de factura: " + idFactura);
            
            Map<String, Object> factura = facturaService.obtenerFacturaCompleta(idFactura);
            
            if (factura != null) {
                System.out.println("✅ Factura encontrada");
                return factura;
            } else {
                System.out.println("❌ Factura no encontrada");
                return Map.of("error", "Factura no encontrada");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error en API: " + e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }
}