package com.Proyecto.Paella.service.Clientes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Service
public class PagoService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // ========================================
    // 💾 CREAR PAGO
    // ========================================
    public Integer crearPago(Integer idFactura, Integer idMetodoPago, Double monto) {
        try {
            System.out.println("🔵 Creando pago");
            System.out.println("   - ID Factura: " + idFactura);
            System.out.println("   - Método Pago: " + idMetodoPago);
            System.out.println("   - Monto: $" + monto);
            
            String sql = """
                INSERT INTO pagos (fecha_pago, hora_pago, monto_pago, estado_pago, id_met_pago_fk, id_factu_pago_fk)
                VALUES (?, ?, ?, 'completado', ?, ?)
            """;
            
            int filasAfectadas = jdbcTemplate.update(sql,
                LocalDate.now(),
                LocalTime.now(),
                monto,
                idMetodoPago,
                idFactura
            );
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Pago creado exitosamente");
                
                // Obtener el ID del pago recién creado
                String sqlId = "SELECT LAST_INSERT_ID()";
                Integer idPago = jdbcTemplate.queryForObject(sqlId, Integer.class);
                
                return idPago;
            } else {
                System.out.println("❌ No se pudo crear el pago");
                return null;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear pago: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al crear pago: " + e.getMessage());
        }
    }
    
    // ========================================
    // 📄 OBTENER PAGO POR ID
    // ========================================
    public Map<String, Object> obtenerPagoPorId(Integer idPago) {
        try {
            System.out.println("🔵 Obteniendo pago: " + idPago);
            
            String sql = """
                SELECT 
                    p.*,
                    mp.tipo_met_pago,
                    mp.des_met_pago
                FROM pagos p
                INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk
                WHERE p.id_pago_pk = ?
            """;
            
            Map<String, Object> pago = jdbcTemplate.queryForMap(sql, idPago);
            
            System.out.println("✅ Pago obtenido");
            return pago;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener pago: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // ========================================
    // 📋 OBTENER PAGOS POR FACTURA
    // ========================================
    public List<Map<String, Object>> obtenerPagosPorFactura(Integer idFactura) {
        try {
            System.out.println("🔵 Obteniendo pagos de factura: " + idFactura);
            
            String sql = """
                SELECT 
                    p.*,
                    mp.tipo_met_pago,
                    mp.des_met_pago
                FROM pagos p
                INNER JOIN metodos_pagos mp ON p.id_met_pago_fk = mp.id_met_pago_pk
                WHERE p.id_factu_pago_fk = ?
                ORDER BY p.fecha_pago DESC, p.hora_pago DESC
            """;
            
            List<Map<String, Object>> pagos = jdbcTemplate.queryForList(sql, idFactura);
            
            System.out.println("✅ Pagos obtenidos: " + pagos.size());
            return pagos;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener pagos: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener pagos");
        }
    }
    
    // ========================================
    // 🔄 ACTUALIZAR ESTADO DEL PAGO
    // ========================================
    public boolean actualizarEstadoPago(Integer idPago, String nuevoEstado) {
        try {
            System.out.println("🔵 Actualizando estado del pago: " + idPago);
            System.out.println("   - Nuevo estado: " + nuevoEstado);
            
            // Validar estado
            if (!nuevoEstado.matches("pendiente|completado|rechazado")) {
                throw new IllegalArgumentException("Estado inválido: " + nuevoEstado);
            }
            
            String sql = "UPDATE pagos SET estado_pago = ? WHERE id_pago_pk = ?";
            
            int filasAfectadas = jdbcTemplate.update(sql, nuevoEstado, idPago);
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Estado del pago actualizado");
                return true;
            } else {
                System.out.println("❌ No se encontró el pago");
                return false;
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar estado: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // ========================================
    // 📊 OBTENER ESTADÍSTICAS DE PAGOS
    // ========================================
    public Map<String, Object> obtenerEstadisticasPagos() {
        try {
            System.out.println("🔵 Obteniendo estadísticas de pagos");
            
            String sql = """
                SELECT 
                    COUNT(*) as total_pagos,
                    SUM(CASE WHEN estado_pago = 'completado' THEN 1 ELSE 0 END) as pagos_completados,
                    SUM(CASE WHEN estado_pago = 'pendiente' THEN 1 ELSE 0 END) as pagos_pendientes,
                    SUM(CASE WHEN estado_pago = 'rechazado' THEN 1 ELSE 0 END) as pagos_rechazados,
                    SUM(CASE WHEN estado_pago = 'completado' THEN monto_pago ELSE 0 END) as total_recaudado
                FROM pagos
            """;
            
            Map<String, Object> estadisticas = jdbcTemplate.queryForMap(sql);
            
            System.out.println("✅ Estadísticas obtenidas");
            return estadisticas;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener estadísticas: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener estadísticas");
        }
    }
    
    // ========================================
    // 📋 OBTENER MÉTODOS DE PAGO DISPONIBLES
    // ========================================
    public List<Map<String, Object>> obtenerMetodosPagoDisponibles() {
        try {
            System.out.println("🔵 Obteniendo métodos de pago disponibles");
            
            String sql = """
                SELECT 
                    id_met_pago_pk,
                    tipo_met_pago,
                    des_met_pago
                FROM metodos_pagos
                ORDER BY id_met_pago_pk
            """;
            
            List<Map<String, Object>> metodos = jdbcTemplate.queryForList(sql);
            
            System.out.println("✅ Métodos de pago obtenidos: " + metodos.size());
            return metodos;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener métodos de pago: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener métodos de pago");
        }
    }
}