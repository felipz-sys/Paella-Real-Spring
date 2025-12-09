package com.Proyecto.Paella.controller.Clientes;

import com.Proyecto.Paella.DTO.PedidoDTO;
import com.Proyecto.Paella.repository.ClientesRPS.BarrioRepository;
import com.Proyecto.Paella.repository.ClientesRPS.MenuRepository;
import com.Proyecto.Paella.repository.ClientesRPS.MesaRepository;
import com.Proyecto.Paella.repository.ClientesRPS.TipoEventoRepository;
import com.Proyecto.Paella.service.Clientes.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.Proyecto.Paella.repository.usuarios.UsuarioAuthRepository;
import Entity.Model.Roles.UsuarioAuth;

@Controller
@RequestMapping("/usuario")
public class ClienteController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private BarrioRepository barrioRepository;
    
    @Autowired
    private TipoEventoRepository tipoEventoRepository;
    
    @Autowired
    private MesaRepository mesaRepository;
    
    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private UsuarioAuthRepository usuarioAuthRepository;
    
    // ========================================
    // 🏠 PÁGINA DE INICIO
    // ========================================
    @GetMapping("/inicio")
    public String mostrarInicio(Model model) {
        System.out.println("🔵 Cargando página de inicio");
        return "usuarios/inicio-usuarios";
    }
    
    // ========================================
    // 📋 VER CARTA DEL MENÚ
    // ========================================
    @GetMapping("/carta")
    public String mostrarCarta(@RequestParam(required = false) Integer idPedido, Model model) {
        try {
            System.out.println("🔵 Cargando carta del menú");
            
            // Cargar todos los menús disponibles
            var menus = menuRepository.listarMenusDisponibles();
            model.addAttribute("menus", menus);
            
            // Si viene de crear un pedido, pasar el ID
            if (idPedido != null) {
                model.addAttribute("idPedido", idPedido);
                System.out.println("✅ ID Pedido en carta: " + idPedido);
            } else {
                System.out.println("⚠️ No hay ID de pedido");
            }
            
            System.out.println("✅ Menús cargados: " + menus.size());
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar la carta: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar la carta");
        }
        
        return "usuarios/index-carta";
    }
    
    // ========================================
    // 🛒 FORMULARIO PARA CREAR PEDIDO
    // ========================================
    @GetMapping("/hacer-pedido")  // ← RUTA CAMBIADA para evitar conflicto
    public String hacerPedido(Model model) {
        try {
            System.out.println("🔵 Cargando formulario de pedido");
            
            // Cargar datos para los selects del formulario
            var barrios = barrioRepository.listarBarrios();
            var tiposEvento = tipoEventoRepository.listarTiposEvento();
            var mesas = mesaRepository.listarMesasDisponibles();
            
            model.addAttribute("barrios", barrios);
            model.addAttribute("tiposEvento", tiposEvento);
            model.addAttribute("mesas", mesas);
            
            System.out.println("✅ Datos cargados:");
            System.out.println("   - Barrios: " + barrios.size());
            System.out.println("   - Tipos evento: " + tiposEvento.size());
            System.out.println("   - Mesas: " + mesas.size());
            
        } catch (Exception e) {
            System.err.println("❌ Error al cargar datos del formulario: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar los datos del formulario");
        }
        
        return "usuarios/index-pedido";
    }
    
    // ========================================
    // 💾 GUARDAR PEDIDO (POST)
    // ========================================
    @PostMapping("/pedido/guardar")
    public String guardarPedido(PedidoDTO pedidoDTO, RedirectAttributes redirectAttributes) {
        try {
            System.out.println("🔵 Procesando nuevo pedido");
            System.out.println("📋 Datos recibidos: " + pedidoDTO);
            
            // Obtener el ID del cliente desde la sesión (usuario autenticado)
            Integer idCliente = 1; // fallback
            try {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    String username = auth.getName();
                    if (username != null) {
                        UsuarioAuth usuario = usuarioAuthRepository.findByNombreUsuario(username);
                        if (usuario != null && usuario.getCliente() != null) {
                            idCliente = usuario.getCliente().getId();
                        }
                    }
                }
            } catch (Exception ex) {
                System.err.println("⚠️ No se pudo obtener cliente desde sesión: " + ex.getMessage());
            }
            
            // ===== VALIDACIONES GENERALES =====
            
            if (pedidoDTO.getTipoPedido() == null || pedidoDTO.getTipoPedido().isEmpty()) {
                System.out.println("❌ Tipo de pedido no seleccionado");
                redirectAttributes.addFlashAttribute("error", "Debe seleccionar un tipo de pedido");
                return "redirect:/usuario/hacer-pedido";
            }
            
            System.out.println("📦 Tipo de pedido: " + pedidoDTO.getTipoPedido());
            
            // ===== VALIDACIONES PARA DOMICILIO =====
            
            if ("domicilio".equalsIgnoreCase(pedidoDTO.getTipoPedido())) {
                System.out.println("🏠 Validando pedido tipo domicilio");
                
                if (pedidoDTO.getDirecDomi() == null || pedidoDTO.getDirecDomi().isEmpty()) {
                    System.out.println("❌ Dirección no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe ingresar la dirección de entrega");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getIdBarrioDomiFk() == null) {
                    System.out.println("❌ Barrio no seleccionado");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar un barrio");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getFechaDomi() == null) {
                    System.out.println("❌ Fecha de entrega no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar la fecha de entrega");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getHoraEntregaDomi() == null) {
                    System.out.println("❌ Hora de entrega no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar la hora de entrega");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                System.out.println("✅ Validaciones de domicilio correctas");
            } 
            
            // ===== VALIDACIONES PARA EVENTO =====
            
            else if ("evento".equalsIgnoreCase(pedidoDTO.getTipoPedido())) {
                System.out.println("🎉 Validando pedido tipo evento");
                
                if (pedidoDTO.getNomEvento() == null || pedidoDTO.getNomEvento().isEmpty()) {
                    System.out.println("❌ Nombre del evento no proporcionado");
                    redirectAttributes.addFlashAttribute("error", "Debe ingresar el nombre del evento");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getFechaEvento() == null) {
                    System.out.println("❌ Fecha del evento no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar la fecha del evento");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getCantInviEvento() == null || pedidoDTO.getCantInviEvento() <= 0) {
                    System.out.println("❌ Cantidad de invitados inválida");
                    redirectAttributes.addFlashAttribute("error", "Debe ingresar la cantidad de invitados");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getHoraInicioEvento() == null) {
                    System.out.println("❌ Hora de inicio no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar la hora de inicio");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getHoraFinEvento() == null) {
                    System.out.println("❌ Hora de fin no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar la hora de fin");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getUbiEvento() == null || pedidoDTO.getUbiEvento().isEmpty()) {
                    System.out.println("❌ Ubicación del evento no proporcionada");
                    redirectAttributes.addFlashAttribute("error", "Debe ingresar la ubicación del evento");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getIdTipoEventoFk() == null) {
                    System.out.println("❌ Tipo de evento no seleccionado");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar un tipo de evento");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                if (pedidoDTO.getIdMesaEventoFk() == null) {
                    System.out.println("❌ Mesa no seleccionada");
                    redirectAttributes.addFlashAttribute("error", "Debe seleccionar una mesa");
                    return "redirect:/usuario/hacer-pedido";
                }
                
                System.out.println("✅ Validaciones de evento correctas");
            }
            
            // ===== CREAR EL PEDIDO =====
            
            Integer idPedido = pedidoService.crearPedido(pedidoDTO, idCliente);

            System.out.println("✅ Pedido creado exitosamente");
            System.out.println("🆔 ID Pedido: " + idPedido);

            // Intentar obtener evento asociado (si se creó)
            Integer idEvento = null;
            try {
                var evento = pedidoService.obtenerEventoPorPedido(idPedido);
                if (evento != null && evento.get("id_evento_pk") != null) {
                    idEvento = ((Number) evento.get("id_evento_pk")).intValue();
                    System.out.println("🆔 ID Evento asociado: " + idEvento);
                    redirectAttributes.addFlashAttribute("success", "¡Pedido creado! Evento registrado con ID: " + idEvento);
                } else {
                    redirectAttributes.addFlashAttribute("success", "¡Pedido creado! Ahora selecciona tus productos");
                }
            } catch (Exception ex) {
                System.err.println("⚠️ No se pudo comprobar evento asociado: " + ex.getMessage());
                redirectAttributes.addFlashAttribute("success", "¡Pedido creado! Ahora selecciona tus productos");
            }

            // Redirigir al carrito, incluir idEvento si existe
            String redirectUrl = "redirect:/usuario/carrito?idPedido=" + idPedido;
            if (idEvento != null) {
                redirectUrl += "&idEvento=" + idEvento;
            }
            return redirectUrl;
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear el pedido: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al crear el pedido: " + e.getMessage());
            return "redirect:/usuario/hacer-pedido";
        }
    }
}