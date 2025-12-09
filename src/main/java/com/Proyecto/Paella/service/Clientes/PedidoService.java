package com.Proyecto.Paella.service.Clientes;

import com.Proyecto.Paella.DTO.PedidoDTO;
import com.Proyecto.Paella.repository.ClientesRPS.PedidoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PedidoService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // ========================================
    // 💾 CREAR PEDIDO (MÉTODO ORIGINAL)
    // ========================================
    public Integer crearPedido(PedidoDTO dto, Integer idCliente) {
        
        // 1. Crear el pedido principal
        Integer idPedido = pedidoRepository.crearPedido(idCliente, dto.getTipoPedido());
        
        // 2. Crear domicilio o evento según el tipo
        if ("domicilio".equalsIgnoreCase(dto.getTipoPedido())) {
            pedidoRepository.crearDomicilio(
                idPedido, 
                dto.getDirecDomi(), 
                dto.getIdBarrioDomiFk(), 
                dto.getFechaDomi(), 
                dto.getHoraEntregaDomi()
            );
        } else if ("evento".equalsIgnoreCase(dto.getTipoPedido())) {
            Integer idEvento = pedidoRepository.crearEvento(
                idPedido, 
                dto.getNomEvento(), 
                dto.getFechaEvento(), 
                dto.getHoraInicioEvento(), 
                dto.getHoraFinEvento(), 
                dto.getUbiEvento(), 
                dto.getCantInviEvento(), 
                dto.getIdTipoEventoFk(),
                dto.getIdMesaEventoFk()
            );
            System.out.println("✅ Evento creado exitosamente con ID: " + idEvento);
        }
        
        return idPedido;
    }
    
    // ========================================
    // 📄 OBTENER PEDIDO POR ID
    // ========================================
    public Map<String, Object> obtenerPedidoPorId(Integer idPedido) {
        try {
            System.out.println("🔵 Obteniendo pedido: " + idPedido);
            
            String sql = """
                SELECT 
                    p.*,
                    c.nom_clien,
                    c.apellido_clien,
                    c.correo_clien,
                    c.tel_cliente,
                    c.direc_clien
                FROM pedidos p
                INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
                WHERE p.id_pedido_pk = ?
            """;
            
            Map<String, Object> pedido = jdbcTemplate.queryForMap(sql, idPedido);
            
            System.out.println("✅ Pedido obtenido");
            return pedido;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener pedido: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // ========================================
    // 📋 OBTENER ITEMS DEL PEDIDO
    // ========================================
    public List<Map<String, Object>> obtenerItemsPedido(Integer idPedido) {
        try {
            System.out.println("🔵 Obteniendo items del pedido: " + idPedido);
            
            String sql = """
                SELECT 
                    dpm.id_detalle_pedido_menu_pk,
                    dpm.cant_detalle_pedi_menu,
                    dpm.precio_detalle_pedi_menu,
                    dpm.subtotal_detalle_pedi_menu,
                    m.id_menu_pk,
                    m.nom_menu,
                    m.img_menu,
                    m.des_menu
                FROM detalles_pedidos_menus dpm
                INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk
                WHERE dpm.id_pedido_menu_fk = ?
                ORDER BY dpm.id_detalle_pedido_menu_pk
            """;
            
            List<Map<String, Object>> items = jdbcTemplate.queryForList(sql, idPedido);
            
            System.out.println("✅ Items obtenidos: " + items.size());
            return items;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener items: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener items del pedido");
        }
    }
    
    // ========================================
    // 🔄 ACTUALIZAR ESTADO DEL PEDIDO
    // ========================================
    public boolean actualizarEstadoPedido(Integer idPedido, String nuevoEstado) {
        try {
            System.out.println("🔵 Actualizando estado del pedido: " + idPedido);
            System.out.println("   - Nuevo estado: " + nuevoEstado);
            
            // Validar estado
            if (!nuevoEstado.matches("pendiente|preparado|listo|entregado|cancelado")) {
                throw new IllegalArgumentException("Estado inválido: " + nuevoEstado);
            }
            
            String sql = "UPDATE pedidos SET estado_pedido = ? WHERE id_pedido_pk = ?";
            
            int filasAfectadas = jdbcTemplate.update(sql, nuevoEstado, idPedido);
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Estado del pedido actualizado");
                return true;
            } else {
                System.out.println("❌ No se encontró el pedido");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar estado: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ========================================
    // 💰 ACTUALIZAR TOTAL DEL PEDIDO
    // ========================================
    public boolean actualizarTotalPedido(Integer idPedido) {
        try {
            System.out.println("🔵 Actualizando total del pedido: " + idPedido);
            
            String sql = """
                UPDATE pedidos 
                SET total_pedido = (
                    SELECT COALESCE(SUM(subtotal_detalle_pedi_menu), 0)
                    FROM detalles_pedidos_menus
                    WHERE id_pedido_menu_fk = ?
                )
                WHERE id_pedido_pk = ?
            """;
            
            int filasAfectadas = jdbcTemplate.update(sql, idPedido, idPedido);
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Total del pedido actualizado");
                return true;
            } else {
                System.out.println("❌ No se pudo actualizar el total");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar total: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ========================================
    // 📊 OBTENER TOTAL DEL PEDIDO
    // ========================================
    public Double obtenerTotalPedido(Integer idPedido) {
        try {
            System.out.println("🔵 Obteniendo total del pedido: " + idPedido);
            
            String sql = """
                SELECT COALESCE(SUM(subtotal_detalle_pedi_menu), 0) as total
                FROM detalles_pedidos_menus
                WHERE id_pedido_menu_fk = ?
            """;
            
            Map<String, Object> resultado = jdbcTemplate.queryForMap(sql, idPedido);
            Double total = ((Number) resultado.get("total")).doubleValue();
            
            System.out.println("✅ Total obtenido: $" + total);
            return total;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener total: " + e.getMessage());
            e.printStackTrace();
            return 0.0;
        }
    }
    
    // ========================================
    // 📋 OBTENER PEDIDOS POR CLIENTE
    // ========================================
    public List<Map<String, Object>> obtenerPedidosPorCliente(Integer idCliente) {
        try {
            System.out.println("🔵 Obteniendo pedidos del cliente: " + idCliente);
            
            String sql = """
                SELECT 
                    p.id_pedido_pk,
                    p.fecha_pedido,
                    p.estado_pedido,
                    p.tipo_pedido,
                    p.total_pedido,
                    COUNT(dpm.id_detalle_pedido_menu_pk) as cantidad_items
                FROM pedidos p
                LEFT JOIN detalles_pedidos_menus dpm ON p.id_pedido_pk = dpm.id_pedido_menu_fk
                WHERE p.id_clien_pedido_fk = ?
                GROUP BY p.id_pedido_pk
                ORDER BY p.fecha_pedido DESC
            """;
            
            List<Map<String, Object>> pedidos = jdbcTemplate.queryForList(sql, idCliente);
            
            System.out.println("✅ Pedidos obtenidos: " + pedidos.size());
            return pedidos;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener pedidos: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener pedidos del cliente");
        }
    }
    
    // ========================================
    // 🔍 VERIFICAR SI PEDIDO TIENE ITEMS
    // ========================================
    public boolean pedidoTieneItems(Integer idPedido) {
        try {
            System.out.println("🔵 Verificando si el pedido tiene items: " + idPedido);
            
            String sql = """
                SELECT COUNT(*) as total
                FROM detalles_pedidos_menus
                WHERE id_pedido_menu_fk = ?
            """;
            
            Map<String, Object> resultado = jdbcTemplate.queryForMap(sql, idPedido);
            Integer total = ((Number) resultado.get("total")).intValue();
            
            boolean tieneItems = total > 0;
            System.out.println("✅ El pedido " + (tieneItems ? "tiene" : "no tiene") + " items");
            
            return tieneItems;
            
        } catch (Exception e) {
            System.err.println("❌ Error al verificar items: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ========================================
    // 🗑️ CANCELAR PEDIDO
    // ========================================
    public boolean cancelarPedido(Integer idPedido, String motivo) {
        try {
            System.out.println("🔵 Cancelando pedido: " + idPedido);
            System.out.println("   - Motivo: " + motivo);
            
            // Actualizar estado a 'cancelado'
            boolean actualizado = actualizarEstadoPedido(idPedido, "cancelado");
            
            if (actualizado) {
                System.out.println("✅ Pedido cancelado exitosamente");
                // Aquí podrías agregar lógica adicional como:
                // - Restaurar inventario
                // - Notificar al cliente
                // - Registrar el motivo en una tabla de auditoría
            }
            
            return actualizado;
            
        } catch (Exception e) {
            System.err.println("❌ Error al cancelar pedido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ========================================
    // 📊 OBTENER ESTADÍSTICAS DEL PEDIDO
    // ========================================
    public Map<String, Object> obtenerEstadisticasPedido(Integer idPedido) {
        try {
            System.out.println("🔵 Obteniendo estadísticas del pedido: " + idPedido);
            
            String sql = """
                SELECT 
                    COUNT(dpm.id_detalle_pedido_menu_pk) as total_items,
                    SUM(dpm.cant_detalle_pedi_menu) as total_productos,
                    COALESCE(SUM(dpm.subtotal_detalle_pedi_menu), 0) as subtotal,
                    p.estado_pedido,
                    p.tipo_pedido,
                    p.fecha_pedido
                FROM pedidos p
                LEFT JOIN detalles_pedidos_menus dpm ON p.id_pedido_pk = dpm.id_pedido_menu_fk
                WHERE p.id_pedido_pk = ?
                GROUP BY p.id_pedido_pk
            """;
            
            Map<String, Object> estadisticas = jdbcTemplate.queryForMap(sql, idPedido);
            
            System.out.println("✅ Estadísticas obtenidas");
            return estadisticas;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener estadísticas: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener estadísticas del pedido");
        }
    }

    // ========================================
    // 📌 OBTENER EVENTO POR ID PEDIDO (WRAPPER)
    // ========================================
    public Map<String, Object> obtenerEventoPorPedido(Integer idPedido) {
        try {
            System.out.println("🔵 Buscando evento asociado al pedido: " + idPedido);
            Map<String, Object> evento = pedidoRepository.obtenerEventoPorPedido(idPedido);
            if (evento != null) {
                System.out.println("✅ Evento encontrado para pedido " + idPedido + ": " + evento.get("id_evento_pk"));
            } else {
                System.out.println("⚠️ No hay evento asociado al pedido " + idPedido);
            }
            return evento;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener evento por pedido: " + e.getMessage());
            return null;
        }
    }

    // ========================================
    // 🚚 OBTENER PEDIDOS LISTOS CON DOMICILIO
    // ========================================
    public List<Map<String, Object>> obtenerPedidosListosDomicilio() {
        try {
            System.out.println("🔵 Obteniendo pedidos listos con domicilio");
            
            String sql = """
                SELECT 
                    p.id_pedido_pk,
                    p.fecha_pedido,
                    p.estado_pedido,
                    p.total_pedido,
                    c.id_clien_pk,
                    c.nom_clien,
                    c.apellido_clien,
                    c.correo_clien,
                    c.tel_cliente,
                    d.id_domi_pk,
                    d.direc_domi,
                    d.fecha_domi,
                    d.hora_entrega_domi,
                    d.estado_domi,
                    b.nom_barrio,
                    GROUP_CONCAT(CONCAT(m.nom_menu, ' (x', dpm.cant_detalle_pedi_menu, ')') 
                        SEPARATOR ', ') as items_pedido,
                    COALESCE(SUM(dpm.subtotal_detalle_pedi_menu), 0) as subtotal
                FROM pedidos p
                INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
                INNER JOIN domicilios d ON p.id_pedido_pk = d.id_pedido_domi_fk
                LEFT JOIN barrios b ON d.id_barrio_domi_fk = b.id_barrio_pk
                LEFT JOIN detalles_pedidos_menus dpm ON p.id_pedido_pk = dpm.id_pedido_menu_fk
                LEFT JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk
                WHERE p.tipo_pedido = 'domicilio'
                GROUP BY p.id_pedido_pk, d.id_domi_pk
                ORDER BY p.fecha_pedido DESC
            """;
            
            List<Map<String, Object>> pedidos = jdbcTemplate.queryForList(sql);
            
            System.out.println("✅ Pedidos obtenidos: " + pedidos.size());
            pedidos.forEach(p -> System.out.println("   - Pedido " + p.get("id_pedido_pk") + " (Domicilio: " + p.get("id_domi_pk") + ", Estado: " + p.get("estado_pedido") + ")"));
            return pedidos;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener pedidos listos: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    public Object obtenerDetallesDomicilio(Integer id) {
        try {
            System.out.println("🔵 Obteniendo detalles del domicilio: " + id);

            String sql = """
                SELECT 
                    p.id_pedido_pk,
                    c.nom_clien,
                    c.apellido_clien,
                    d.id_domi_pk,
                    d.direc_domi,
                    d.fecha_domi,
                    d.hora_entrega_domi,
                    d.estado_domi,
                    b.nom_barrio
                FROM pedidos p
                INNER JOIN domicilios d ON p.id_pedido_pk = d.id_pedido_domi_fk
                INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
                LEFT JOIN barrios b ON d.id_barrio_domi_fk = b.id_barrio_pk
                WHERE d.id_domi_pk = ?
            """;

            Map<String, Object> detalles = jdbcTemplate.queryForMap(sql, id);
            System.out.println("✅ Detalles del domicilio obtenidos");
            return detalles;

        } catch (Exception e) {
            System.err.println("❌ Error al obtener detalles del domicilio: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    public List<Map<String, Object>> obtenerDetallesPedido(Integer idPedido) {
        try {
            System.out.println("🔵 Obteniendo detalles del pedido: " + idPedido);

            String sql = """
                SELECT 
                    dpm.id_detalle_pedido_menu_pk as id_detalle,
                    dpm.cant_detalle_pedi_menu as cant_item,
                    dpm.precio_detalle_pedi_menu as precio_unitario,
                    dpm.subtotal_detalle_pedi_menu as subtotal_item,
                    m.id_menu_pk as id_menu,
                    m.nom_menu as nom_menu,
                    m.des_menu as desc_menu
                FROM detalles_pedidos_menus dpm
                INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk
                WHERE dpm.id_pedido_menu_fk = ?
                ORDER BY dpm.id_detalle_pedido_menu_pk
            """;

            List<Map<String, Object>> items = jdbcTemplate.queryForList(sql, idPedido);
            System.out.println("✅ Detalles del pedido obtenidos: " + items.size());
            return items;

        } catch (Exception e) {
            System.err.println("❌ Error al obtener detalles del pedido: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
}