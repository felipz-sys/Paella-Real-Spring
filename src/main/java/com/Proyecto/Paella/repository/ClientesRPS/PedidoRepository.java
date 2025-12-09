package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Repository
public class PedidoRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // ========================================
    // MÉTODOS EXISTENTES (CONSERVADOS)
    // ========================================
    
    /**
     * Crear pedido y devolver el ID generado
     */
    public Integer crearPedido(Integer idCliente, String tipoPedido) {
        String sql = "INSERT INTO pedidos (fecha_pedido, estado_pedido, tipo_pedido, total_pedido, id_clien_pedido_fk) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
            ps.setString(2, "pendiente");
            ps.setString(3, tipoPedido);
            ps.setDouble(4, 0.00);
            ps.setInt(5, idCliente);
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.intValue();
        }
        throw new RuntimeException("No se pudo obtener el ID del pedido creado");
    }
    
    /**
     * Crear domicilio
     */
    public void crearDomicilio(Integer idPedido, String direccion, Integer idBarrio, 
                               LocalDate fecha, LocalTime hora) {
        String sql = "INSERT INTO domicilios (direc_domi, fecha_domi, hora_entrega_domi, estado_domi, " +
                     "id_pedido_domi_fk, id_barrio_domi_fk) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql, direccion, fecha, hora, "pendiente", idPedido, idBarrio);
    }
    
    /**
     * Crear evento
     */
    public Integer crearEvento(Integer idPedido, String nombre, LocalDate fecha, 
                           LocalTime horaInicio, LocalTime horaFin, String ubicacion, 
                           Integer cantInvitados, Integer idTipoEvento, Integer idMesa) {
        String sql = "INSERT INTO eventos (nom_evento, fecha_evento, hora_inicio_evento, hora_fin_evento, " +
                     "ubi_evento, cant_invi_evento, estado_evento, id_tipo_evento_fk, " +
                     "id_mesa_evento_fk, id_pedido_evento_fk) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setDate(2, java.sql.Date.valueOf(fecha));
            ps.setTime(3, java.sql.Time.valueOf(horaInicio));
            ps.setTime(4, java.sql.Time.valueOf(horaFin));
            ps.setString(5, ubicacion);
            ps.setInt(6, cantInvitados);
            ps.setString(7, "pendiente");
            ps.setInt(8, idTipoEvento);
            ps.setInt(9, idMesa);
            ps.setInt(10, idPedido);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            Integer idEvento = key.intValue();
            System.out.println("✅ Evento creado con ID: " + idEvento);
            return idEvento;
        }
        throw new RuntimeException("No se pudo obtener el ID del evento creado");
    }
    
    // ========================================
    // MÉTODOS NUEVOS (REQUERIDOS POR FACTURASERVICE)
    // ========================================
    
    /**
     * Actualizar el estado de un pedido
     */
    public void actualizarEstadoPedido(Integer idPedido, String nuevoEstado) {
        String sql = "UPDATE pedidos SET estado_pedido = ? WHERE id_pedido_pk = ?";
        int filasActualizadas = jdbcTemplate.update(sql, nuevoEstado, idPedido);
        
        if (filasActualizadas == 0) {
            throw new RuntimeException("No se encontró el pedido con ID: " + idPedido);
        }
        
        System.out.println("✅ Estado del pedido " + idPedido + " actualizado a: " + nuevoEstado);
    }
    
    /**
     * Actualizar el total de un pedido
     */
    public void actualizarTotalPedido(Integer idPedido, BigDecimal nuevoTotal) {
        String sql = "UPDATE pedidos SET total_pedido = ? WHERE id_pedido_pk = ?";
        int filasActualizadas = jdbcTemplate.update(sql, nuevoTotal, idPedido);
        
        if (filasActualizadas == 0) {
            throw new RuntimeException("No se encontró el pedido con ID: " + idPedido);
        }
        
        System.out.println("✅ Total del pedido " + idPedido + " actualizado a: $" + nuevoTotal);
    }
    
    /**
     * Obtener un pedido por ID con información completa
     */
    public Map<String, Object> obtenerPedidoPorId(Integer idPedido) {
        String sql = "SELECT p.*, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) AS nombre_cliente, " +
                     "c.correo_clien, " +
                     "c.tel_cliente, " +
                     "c.direc_clien " +
                     "FROM pedidos p " +
                     "INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk " +
                     "WHERE p.id_pedido_pk = ?";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idPedido);
        
        if (results.isEmpty()) {
            throw new RuntimeException("No se encontró el pedido con ID: " + idPedido);
        }
        
        return results.get(0);
    }
    
    /**
     * Listar todos los pedidos de un cliente
     */
    public List<Map<String, Object>> listarPedidosPorCliente(Integer idCliente) {
        String sql = "SELECT p.*, " +
                     "d.direc_domi, d.estado_domi, " +
                     "e.nom_evento, e.estado_evento " +
                     "FROM pedidos p " +
                     "LEFT JOIN domicilios d ON p.id_pedido_pk = d.id_pedido_domi_fk " +
                     "LEFT JOIN eventos e ON p.id_pedido_pk = e.id_pedido_evento_fk " +
                     "WHERE p.id_clien_pedido_fk = ? " +
                     "ORDER BY p.fecha_pedido DESC";
        
        return jdbcTemplate.queryForList(sql, idCliente);
    }
    
    /**
     * Listar todos los pedidos (para administrador)
     */
    public List<Map<String, Object>> listarTodosPedidos() {
        String sql = "SELECT p.*, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) AS nombre_cliente, " +
                     "c.tel_cliente " +
                     "FROM pedidos p " +
                     "INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk " +
                     "ORDER BY p.fecha_pedido DESC";
        
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Obtener pedidos pendientes
     */
    public List<Map<String, Object>> obtenerPedidosPendientes() {
        String sql = "SELECT p.*, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) AS nombre_cliente, " +
                     "c.tel_cliente " +
                     "FROM pedidos p " +
                     "INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk " +
                     "WHERE p.estado_pedido = 'pendiente' " +
                     "ORDER BY p.fecha_pedido ASC";
        
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Contar pedidos por estado
     */
    public int contarPedidosPorEstado(String estado) {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE estado_pedido = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, estado);
        return count != null ? count : 0;
    }
    
    /**
     * Obtener detalles del domicilio de un pedido
     */
    public Map<String, Object> obtenerDomicilioPorPedido(Integer idPedido) {
        String sql = "SELECT d.*, b.nom_barrio, l.nom_local " +
                     "FROM domicilios d " +
                     "INNER JOIN barrios b ON d.id_barrio_domi_fk = b.id_barrio_pk " +
                     "INNER JOIN localidades l ON b.id_local_barrio_fk = l.id_local_pk " +
                     "WHERE d.id_pedido_domi_fk = ?";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idPedido);
        return results.isEmpty() ? null : results.get(0);
    }
    
    /**
     * Obtener detalles del evento de un pedido
     */
    public Map<String, Object> obtenerEventoPorPedido(Integer idPedido) {
        String sql = "SELECT e.*, te.nom_tipo_evento, m.num_mesa, m.capa_mesa " +
                     "FROM eventos e " +
                     "INNER JOIN tipos_eventos te ON e.id_tipo_evento_fk = te.id_tipo_evento_pk " +
                     "INNER JOIN mesas_eventos m ON e.id_mesa_evento_fk = m.id_mesa_pk " +
                     "WHERE e.id_pedido_evento_fk = ?";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idPedido);
        return results.isEmpty() ? null : results.get(0);
    }
    
    /**
     * Actualizar estado del domicilio
     */
    public void actualizarEstadoDomicilio(Integer idPedido, String nuevoEstado) {
        String sql = "UPDATE domicilios SET estado_domi = ? WHERE id_pedido_domi_fk = ?";
        jdbcTemplate.update(sql, nuevoEstado, idPedido);
    }
    
    /**
     * Actualizar estado del evento
     */
    public void actualizarEstadoEvento(Integer idPedido, String nuevoEstado) {
        String sql = "UPDATE eventos SET estado_evento = ? WHERE id_pedido_evento_fk = ?";
        jdbcTemplate.update(sql, nuevoEstado, idPedido);
    }
    
    /**
     * Eliminar un pedido (solo si no tiene factura asociada)
     */
    public void eliminarPedido(Integer idPedido) {
        // Primero verificar si tiene factura
        String sqlCheck = "SELECT COUNT(*) FROM facturas WHERE id_pedido_factu_fk = ?";
        Integer countFacturas = jdbcTemplate.queryForObject(sqlCheck, Integer.class, idPedido);
        
        if (countFacturas != null && countFacturas > 0) {
            throw new RuntimeException("No se puede eliminar el pedido porque tiene una factura asociada");
        }
        
        // Eliminar domicilio o evento si existe
        jdbcTemplate.update("DELETE FROM domicilios WHERE id_pedido_domi_fk = ?", idPedido);
        jdbcTemplate.update("DELETE FROM eventos WHERE id_pedido_evento_fk = ?", idPedido);
        
        // Eliminar detalles del pedido
        jdbcTemplate.update("DELETE FROM detalles_pedidos_menus WHERE id_pedido_menu_fk = ?", idPedido);
        
        // Eliminar el pedido
        String sql = "DELETE FROM pedidos WHERE id_pedido_pk = ?";
        jdbcTemplate.update(sql, idPedido);
        
        System.out.println("✅ Pedido " + idPedido + " eliminado correctamente");
    }
}