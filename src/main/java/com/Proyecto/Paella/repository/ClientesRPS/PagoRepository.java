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
public class PagoRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * Insertar un nuevo pago
     */
    public Integer insertarPago(LocalDate fecha, LocalTime hora, BigDecimal monto, 
                                 String estado, Integer idMetodoPago, Integer idFactura) {
        String sql = "INSERT INTO pagos (fecha_pago, hora_pago, monto_pago, estado_pago, id_met_pago_fk, id_factu_pago_fk) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            ps.setTime(2, java.sql.Time.valueOf(hora));
            ps.setBigDecimal(3, monto);
            ps.setString(4, estado);
            ps.setInt(5, idMetodoPago);
            ps.setInt(6, idFactura);
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.intValue();
        }
        throw new RuntimeException("No se pudo obtener el ID del pago creado");
    }
    
    /**
     * Obtener pago por ID
     */
    public Map<String, Object> obtenerPagoPorId(Integer idPago) {
        String sql = "SELECT p.*, mp.tipo_met_pago, mp.des_met_pago, " +
                     "f.total_factu, f.fecha_factu " +
                     "FROM pagos p " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "INNER JOIN facturas f ON p.id_factu_pago_fk = f.id_factu_pk " +
                     "WHERE p.id_pago_pk = ?";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idPago);
        return results.isEmpty() ? null : results.get(0);
    }
    
    /**
     * Obtener pago por ID de factura
     */
    public Map<String, Object> obtenerPagoPorFactura(Integer idFactura) {
        String sql = "SELECT p.*, mp.tipo_met_pago, mp.des_met_pago " +
                     "FROM pagos p " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "WHERE p.id_factu_pago_fk = ?";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idFactura);
        return results.isEmpty() ? null : results.get(0);
    }
    
    /**
     * Actualizar estado del pago
     */
    public void actualizarEstadoPago(Integer idPago, String nuevoEstado) {
        String sql = "UPDATE pagos SET estado_pago = ? WHERE id_pago_pk = ?";
        jdbcTemplate.update(sql, nuevoEstado, idPago);
    }
    
    /**
     * Confirmar pago en efectivo (empleado recibe el dinero)
     */
    public void confirmarPagoEfectivo(Integer idPago, Integer idEmpleado) {
        String sql = "UPDATE pagos SET estado_pago = 'completado' WHERE id_pago_pk = ?";
        jdbcTemplate.update(sql, idPago);
        
        // Log del empleado que confirmó el pago
        System.out.println("✅ Pago en efectivo confirmado por empleado ID: " + idEmpleado);
    }
    
    /**
     * Obtener pagos pendientes en efectivo (para empleados)
     */
    public List<Map<String, Object>> obtenerPagosPendientesEfectivo() {
        String sql = "SELECT p.*, f.id_pedido_factu_fk, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) as nombre_cliente, " +
                     "c.direc_clien, c.tel_cliente, " +
                     "ped.estado_pedido " +
                     "FROM pagos p " +
                     "INNER JOIN facturas f ON p.id_factu_pago_fk = f.id_factu_pk " +
                     "INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk " +
                     "INNER JOIN pedidos ped ON f.id_pedido_factu_fk = ped.id_pedido_pk " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "WHERE p.estado_pago = 'pendiente' " +
                     "AND mp.tipo_met_pago = 'efectivo' " +
                     "ORDER BY p.fecha_pago DESC, p.hora_pago DESC";
        
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Obtener todos los pagos pendientes
     */
    public List<Map<String, Object>> obtenerPagosPendientes() {
        String sql = "SELECT p.*, " +
                     "f.id_factu_pk, " +
                     "f.total_factu, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) AS nombre_cliente, " +
                     "mp.tipo_met_pago " +
                     "FROM pagos p " +
                     "INNER JOIN facturas f ON p.id_factu_pago_fk = f.id_factu_pk " +
                     "INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "WHERE p.estado_pago = 'pendiente' " +
                     "ORDER BY p.fecha_pago DESC, p.hora_pago DESC";
        
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Obtener historial de pagos por cliente
     */
    public List<Map<String, Object>> obtenerPagosPorCliente(Integer idCliente) {
        String sql = "SELECT p.*, " +
                     "f.id_factu_pk, " +
                     "f.total_factu, " +
                     "mp.tipo_met_pago " +
                     "FROM pagos p " +
                     "INNER JOIN facturas f ON p.id_factu_pago_fk = f.id_factu_pk " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "WHERE f.id_clien_factu_fk = ? " +
                     "ORDER BY p.fecha_pago DESC, p.hora_pago DESC";
        
        return jdbcTemplate.queryForList(sql, idCliente);
    }
    
    /**
     * Listar todos los pagos (para reportes)
     */
    public List<Map<String, Object>> listarTodosPagos() {
        String sql = "SELECT p.*, mp.tipo_met_pago, " +
                     "f.id_factu_pk, f.total_factu, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) as nombre_cliente " +
                     "FROM pagos p " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "INNER JOIN facturas f ON p.id_factu_pago_fk = f.id_factu_pk " +
                     "INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk " +
                     "ORDER BY p.fecha_pago DESC, p.hora_pago DESC";
        
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Listar todos los métodos de pago disponibles
     */
    public List<Map<String, Object>> listarMetodosPago() {
        String sql = "SELECT * FROM metodos_pagos ORDER BY id_met_pago_pk";
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Obtener método de pago por ID
     */
    public Map<String, Object> obtenerMetodoPagoPorId(Integer idMetodoPago) {
        String sql = "SELECT * FROM metodos_pagos WHERE id_met_pago_pk = ?";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idMetodoPago);
        return results.isEmpty() ? null : results.get(0);
    }
    
    /**
     * Verificar si un pago ya fue completado
     */
    public boolean isPagoCompletado(Integer idPago) {
        String sql = "SELECT estado_pago FROM pagos WHERE id_pago_pk = ?";
        try {
            String estado = jdbcTemplate.queryForObject(sql, String.class, idPago);
            return "completado".equalsIgnoreCase(estado);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Obtener total de pagos por método en un rango de fechas
     */
    public List<Map<String, Object>> obtenerTotalesPorMetodo(LocalDate fechaInicio, LocalDate fechaFin) {
        String sql = "SELECT mp.tipo_met_pago, " +
                     "COUNT(p.id_pago_pk) as total_pagos, " +
                     "SUM(p.monto_pago) as monto_total, " +
                     "AVG(p.monto_pago) as promedio " +
                     "FROM pagos p " +
                     "INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk " +
                     "WHERE p.fecha_pago BETWEEN ? AND ? " +
                     "AND p.estado_pago = 'completado' " +
                     "GROUP BY mp.tipo_met_pago";
        
        return jdbcTemplate.queryForList(sql, 
            java.sql.Date.valueOf(fechaInicio), 
            java.sql.Date.valueOf(fechaFin));
    }
    
    /**
     * Obtener estadísticas de pagos del día
     */
    public Map<String, Object> obtenerEstadisticasDelDia() {
        String sql = "SELECT " +
                     "COUNT(*) as total_pagos, " +
                     "SUM(CASE WHEN estado_pago = 'completado' THEN 1 ELSE 0 END) as completados, " +
                     "SUM(CASE WHEN estado_pago = 'pendiente' THEN 1 ELSE 0 END) as pendientes, " +
                     "SUM(CASE WHEN estado_pago = 'completado' THEN monto_pago ELSE 0 END) as total_recaudado " +
                     "FROM pagos " +
                     "WHERE DATE(fecha_pago) = CURDATE()";
        
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
        return results.isEmpty() ? null : results.get(0);
    }
}