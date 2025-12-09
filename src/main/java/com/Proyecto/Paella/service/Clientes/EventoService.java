package com.Proyecto.Paella.service.Clientes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class EventoService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Obtener todos los eventos con detalles del cliente y pedido
     */
    public List<Map<String, Object>> obtenerTodosLosEventos() {
        String sql = """
            SELECT 
                e.id_evento_pk,
                e.nom_evento,
                e.fecha_evento,
                e.hora_inicio_evento,
                e.hora_fin_evento,
                e.ubi_evento,
                e.cant_invi_evento,
                e.estado_evento,
                e.id_tipo_evento_fk,
                e.id_mesa_evento_fk,
                e.id_pedido_evento_fk,
                te.nom_tipo_evento,
                me.num_mesa,
                me.capa_mesa,
                p.id_clien_pedido_fk,
                c.nom_clien,
                c.apellido_clien,
                c.correo_clien,
                c.tel_cliente
            FROM eventos e
            LEFT JOIN tipos_eventos te ON e.id_tipo_evento_fk = te.id_tipo_evento_pk
            LEFT JOIN mesas_eventos me ON e.id_mesa_evento_fk = me.id_mesa_pk
            LEFT JOIN pedidos p ON e.id_pedido_evento_fk = p.id_pedido_pk
            LEFT JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
            ORDER BY e.fecha_evento DESC
            """;
        
        try {
            List<Map<String, Object>> eventos = jdbcTemplate.queryForList(sql);
            System.out.println("✅ Eventos cargados: " + eventos.size());
            return eventos;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener eventos: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Obtener un evento específico con todos sus detalles
     */
    public Map<String, Object> obtenerEventoCompleto(Integer idEvento) {
        String sql = """
            SELECT 
                e.id_evento_pk,
                e.nom_evento,
                e.fecha_evento,
                e.hora_inicio_evento,
                e.hora_fin_evento,
                e.ubi_evento,
                e.cant_invi_evento,
                e.estado_evento,
                e.id_tipo_evento_fk,
                e.id_mesa_evento_fk,
                e.id_pedido_evento_fk,
                te.nom_tipo_evento,
                me.num_mesa,
                me.capa_mesa,
                p.id_clien_pedido_fk,
                c.id_clien_pk,
                c.nom_clien,
                c.apellido_clien,
                c.correo_clien,
                c.tel_cliente,
                c.direc_clien
            FROM eventos e
            LEFT JOIN tipos_eventos te ON e.id_tipo_evento_fk = te.id_tipo_evento_pk
            LEFT JOIN mesas_eventos me ON e.id_mesa_evento_fk = me.id_mesa_pk
            LEFT JOIN pedidos p ON e.id_pedido_evento_fk = p.id_pedido_pk
            LEFT JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
            WHERE e.id_evento_pk = ?
            """;
        
        try {
            List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, idEvento);
            if (result.isEmpty()) {
                System.err.println("⚠️ No se encontró el evento con id: " + idEvento);
                return Map.of();
            }
            Map<String, Object> evento = result.get(0);
            System.out.println("✅ Evento cargado: " + evento.get("nom_evento"));
            return evento;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener evento: " + e.getMessage());
            e.printStackTrace();
            return Map.of();
        }
    }

    /**
     * Obtener eventos por estado
     */
    public List<Map<String, Object>> obtenerEventosPorEstado(String estado) {
        String sql = """
            SELECT 
                e.id_evento_pk,
                e.nom_evento,
                e.fecha_evento,
                e.hora_inicio_evento,
                e.hora_fin_evento,
                e.ubi_evento,
                e.cant_invi_evento,
                e.estado_evento,
                te.nom_tipo_evento,
                me.num_mesa,
                c.nom_clien,
                c.apellido_clien
            FROM eventos e
            LEFT JOIN tipos_eventos te ON e.id_tipo_evento_fk = te.id_tipo_evento_pk
            LEFT JOIN mesas_eventos me ON e.id_mesa_evento_fk = me.id_mesa_pk
            LEFT JOIN pedidos p ON e.id_pedido_evento_fk = p.id_pedido_pk
            LEFT JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
            WHERE e.estado_evento = ?
            ORDER BY e.fecha_evento DESC
            """;
        
        try {
            List<Map<String, Object>> eventos = jdbcTemplate.queryForList(sql, estado);
            System.out.println("✅ Eventos con estado '" + estado + "' cargados: " + eventos.size());
            return eventos;
        } catch (Exception e) {
            System.err.println("❌ Error al obtener eventos por estado: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Actualizar el estado de un evento
     */
    public boolean actualizarEstadoEvento(Integer idEvento, String nuevoEstado) {
        String sql = "UPDATE eventos SET estado_evento = ? WHERE id_evento_pk = ?";
        
        try {
            int rowsAffected = jdbcTemplate.update(sql, nuevoEstado, idEvento);
            if (rowsAffected > 0) {
                System.out.println("✅ Estado del evento actualizado a: " + nuevoEstado);
                return true;
            } else {
                System.err.println("❌ No se encontró el evento con id: " + idEvento);
                return false;
            }
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar estado: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Eliminar un evento
     */
    public boolean eliminarEvento(Integer idEvento) {
        String sql = "DELETE FROM eventos WHERE id_evento_pk = ?";
        
        try {
            int rowsAffected = jdbcTemplate.update(sql, idEvento);
            if (rowsAffected > 0) {
                System.out.println("✅ Evento eliminado");
                return true;
            } else {
                System.err.println("❌ No se encontró el evento con id: " + idEvento);
                return false;
            }
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar evento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
