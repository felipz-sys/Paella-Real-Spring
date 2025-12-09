package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MetodoPagoRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // ========================================
    // 📋 LISTAR MÉTODOS DE PAGO
    // ========================================
    public List<Map<String, Object>> listarMetodosPago() {
        try {
            System.out.println("🔵 Listando métodos de pago");
            
            String sql = """
                SELECT 
                    id_met_pago_pk,
                    tipo_met_pago,
                    des_met_pago
                FROM metodos_pagos
                ORDER BY id_met_pago_pk
            """;
            
            List<Map<String, Object>> metodos = jdbcTemplate.queryForList(sql);
            
            System.out.println("✅ Métodos de pago listados: " + metodos.size());
            return metodos;
            
        } catch (Exception e) {
            System.err.println("❌ Error al listar métodos de pago: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al listar métodos de pago");
        }
    }
    
    // ========================================
    // 📄 OBTENER MÉTODO DE PAGO POR ID
    // ========================================
    public Map<String, Object> obtenerMetodoPagoPorId(Integer idMetodo) {
        try {
            System.out.println("🔵 Obteniendo método de pago: " + idMetodo);
            
            String sql = """
                SELECT 
                    id_met_pago_pk,
                    tipo_met_pago,
                    des_met_pago
                FROM metodos_pagos
                WHERE id_met_pago_pk = ?
            """;
            
            Map<String, Object> metodo = jdbcTemplate.queryForMap(sql, idMetodo);
            
            System.out.println("✅ Método de pago obtenido");
            return metodo;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener método de pago: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // ========================================
    // 🔍 BUSCAR MÉTODO POR TIPO
    // ========================================
    public Map<String, Object> buscarMetodoPorTipo(String tipo) {
        try {
            System.out.println("🔵 Buscando método de pago por tipo: " + tipo);
            
            String sql = """
                SELECT 
                    id_met_pago_pk,
                    tipo_met_pago,
                    des_met_pago
                FROM metodos_pagos
                WHERE tipo_met_pago = ?
            """;
            
            Map<String, Object> metodo = jdbcTemplate.queryForMap(sql, tipo);
            
            System.out.println("✅ Método de pago encontrado");
            return metodo;
            
        } catch (Exception e) {
            System.err.println("❌ Error al buscar método de pago: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}