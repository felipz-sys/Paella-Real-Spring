package com.Proyecto.Paella.service.Clientes;

import com.Proyecto.Paella.DTO.FacturaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Service
public class FacturaService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    // ========================================
    // 💾 CREAR FACTURA CON PAGO - CORREGIDO
    // ========================================
    @Transactional
    public Integer crearFacturaConPago(FacturaDTO dto) {
        System.out.println("🔵 Creando factura y pago");
        System.out.println("   📊 Datos recibidos:");
        System.out.println("   - ID Cliente: " + dto.getIdClienFactuFk());
        System.out.println("   - ID Pedido: " + dto.getIdPedidoFactuFk());
        System.out.println("   - Total: $" + dto.getTotalFactu());
        System.out.println("   - Método Pago: " + dto.getIdMetPagoFk());
        System.out.println("   - Monto Pago: $" + dto.getMontoPago());
        
        try {
            // ✅ PASO 1: Insertar FACTURA con KeyHolder
            String sqlFactura = """
                INSERT INTO facturas (fecha_factu, hora_factu, total_factu, id_clien_factu_fk, id_pedido_factu_fk)
                VALUES (?, ?, ?, ?, ?)
            """;
            
            KeyHolder keyHolderFactura = new GeneratedKeyHolder();
            
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sqlFactura, Statement.RETURN_GENERATED_KEYS);
                ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
                ps.setTime(2, java.sql.Time.valueOf(LocalTime.now()));
                ps.setDouble(3, dto.getTotalFactu());
                ps.setInt(4, dto.getIdClienFactuFk());
                ps.setInt(5, dto.getIdPedidoFactuFk());
                return ps;
            }, keyHolderFactura);
            
            // Obtener el ID generado
            Number keyFactura = keyHolderFactura.getKey();
            if (keyFactura == null) {
                throw new RuntimeException("No se pudo obtener el ID de la factura");
            }
            
            Integer idFactura = keyFactura.intValue();
            System.out.println("✅ Factura creada con ID: " + idFactura);
            
            // ✅ PASO 2: Insertar PAGO
            String sqlPago = """
                INSERT INTO pagos (fecha_pago, hora_pago, monto_pago, estado_pago, id_met_pago_fk, id_factu_pago_fk)
                VALUES (?, ?, ?, ?, ?, ?)
            """;
            
            KeyHolder keyHolderPago = new GeneratedKeyHolder();
            
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sqlPago, Statement.RETURN_GENERATED_KEYS);
                ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
                ps.setTime(2, java.sql.Time.valueOf(LocalTime.now()));
                ps.setDouble(3, dto.getMontoPago());
                ps.setString(4, "completado");
                ps.setInt(5, dto.getIdMetPagoFk());
                ps.setInt(6, idFactura);
                return ps;
            }, keyHolderPago);
            
            Number keyPago = keyHolderPago.getKey();
            if (keyPago != null) {
                System.out.println("✅ Pago registrado con ID: " + keyPago.intValue());
            }
            
            System.out.println("🎉 Factura y pago creados exitosamente");
            
            return idFactura;
            
        } catch (Exception e) {
            System.err.println("❌ ERROR al crear factura y pago:");
            System.err.println("   Mensaje: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al crear factura: " + e.getMessage(), e);
        }
    }
    
    // ========================================
    // 📄 OBTENER FACTURA COMPLETA - CORREGIDO ✅
    // ========================================
    public Map<String, Object> obtenerFacturaCompleta(Integer idFactura) {
        System.out.println("🔵 Obteniendo factura completa: " + idFactura);
        
        try {
            String sql = """
                SELECT 
                    f.id_factu_pk,
                    f.fecha_factu,
                    f.hora_factu,
                    f.total_factu,
                    c.nom_clien,
                    c.apellido_clien,
                    c.correo_clien,
                    c.tel_cliente,
                    c.direc_clien,
                    ped.id_pedido_pk,
                    ped.fecha_pedido,
                    ped.tipo_pedido,
                    ped.estado_pedido,
                    pag.id_pago_pk,
                    pag.monto_pago,
                    pag.estado_pago,
                    mp.tipo_met_pago,
                    mp.des_met_pago
                FROM facturas f
                INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk
                INNER JOIN pedidos ped ON f.id_pedido_factu_fk = ped.id_pedido_pk
                INNER JOIN pagos pag ON pag.id_factu_pago_fk = f.id_factu_pk
                INNER JOIN metodos_pagos mp ON pag.id_met_pago_fk = mp.id_met_pago_pk
                WHERE f.id_factu_pk = ?
            """;
            
            Map<String, Object> factura = jdbcTemplate.queryForMap(sql, idFactura);
            
            // ✅ CONVERTIR java.sql.Date y java.sql.Time a LocalDate y LocalTime
            System.out.println("🔄 Convirtiendo fechas y horas...");
            
            if (factura.get("fecha_factu") instanceof java.sql.Date) {
                java.sql.Date sqlDate = (java.sql.Date) factura.get("fecha_factu");
                factura.put("fecha_factu", sqlDate.toLocalDate());
                System.out.println("   ✅ fecha_factu convertida");
            }
            
            if (factura.get("hora_factu") instanceof java.sql.Time) {
                java.sql.Time sqlTime = (java.sql.Time) factura.get("hora_factu");
                factura.put("hora_factu", sqlTime.toLocalTime());
                System.out.println("   ✅ hora_factu convertida");
            }
            
            if (factura.get("fecha_pedido") instanceof java.sql.Date) {
                java.sql.Date sqlDate = (java.sql.Date) factura.get("fecha_pedido");
                factura.put("fecha_pedido", sqlDate.toLocalDate());
                System.out.println("   ✅ fecha_pedido convertida");
            }
            
            // Obtener items del pedido
            Integer idPedido = (Integer) factura.get("id_pedido_pk");
            
            String sqlItems = """
                SELECT 
                    dpm.cant_detalle_pedi_menu,
                    m.nom_menu,
                    dpm.precio_detalle_pedi_menu,
                    dpm.subtotal_detalle_pedi_menu
                FROM detalles_pedidos_menus dpm
                INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk
                WHERE dpm.id_pedido_menu_fk = ?
            """;
            
            List<Map<String, Object>> items = jdbcTemplate.queryForList(sqlItems, idPedido);
            factura.put("items", items);
            System.out.println("   ✅ Items cargados: " + items.size());
            
            // Si es domicilio, obtener datos de entrega
            if ("domicilio".equals(factura.get("tipo_pedido"))) {
                try {
                    String sqlDomicilio = """
                        SELECT 
                            d.direc_domi,
                            d.fecha_domi,
                            d.hora_entrega_domi,
                            d.estado_domi,
                            b.nom_barrio,
                            l.nom_local
                        FROM domicilios d
                        INNER JOIN barrios b ON d.id_barrio_domi_fk = b.id_barrio_pk
                        INNER JOIN localidades l ON b.id_local_barrio_fk = l.id_local_pk
                        WHERE d.id_pedido_domi_fk = ?
                    """;
                    
                    Map<String, Object> domicilio = jdbcTemplate.queryForMap(sqlDomicilio, idPedido);
                    
                    // ✅ Convertir fechas del domicilio también
                    if (domicilio.get("fecha_domi") instanceof java.sql.Date) {
                        java.sql.Date sqlDate = (java.sql.Date) domicilio.get("fecha_domi");
                        domicilio.put("fecha_domi", sqlDate.toLocalDate());
                        System.out.println("   ✅ fecha_domi convertida");
                    }
                    
                    if (domicilio.get("hora_entrega_domi") instanceof java.sql.Time) {
                        java.sql.Time sqlTime = (java.sql.Time) domicilio.get("hora_entrega_domi");
                        domicilio.put("hora_entrega_domi", sqlTime.toLocalTime());
                        System.out.println("   ✅ hora_entrega_domi convertida");
                    }
                    
                    factura.put("domicilio", domicilio);
                    System.out.println("   ✅ Datos de domicilio cargados");
                    
                } catch (Exception e) {
                    System.out.println("⚠️ No se encontraron datos de domicilio: " + e.getMessage());
                    factura.put("domicilio", null);
                }
            }
            
            System.out.println("✅ Factura completa obtenida y convertida");
            return factura;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener factura: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // ========================================
    // 📋 OBTENER FACTURAS POR CLIENTE - CORREGIDO ✅
    // ========================================
    public List<Map<String, Object>> obtenerFacturasPorCliente(Integer idCliente) {
        System.out.println("🔵 Obteniendo facturas del cliente: " + idCliente);
        
        try {
            String sql = """
                SELECT 
                    f.id_factu_pk,
                    f.fecha_factu,
                    f.hora_factu,
                    f.total_factu,
                    ped.tipo_pedido,
                    ped.estado_pedido,
                    pag.estado_pago,
                    mp.tipo_met_pago
                FROM facturas f
                INNER JOIN pedidos ped ON f.id_pedido_factu_fk = ped.id_pedido_pk
                INNER JOIN pagos pag ON pag.id_factu_pago_fk = f.id_factu_pk
                INNER JOIN metodos_pagos mp ON pag.id_met_pago_fk = mp.id_met_pago_pk
                WHERE f.id_clien_factu_fk = ?
                ORDER BY f.fecha_factu DESC, f.hora_factu DESC
            """;
            
            List<Map<String, Object>> facturas = jdbcTemplate.queryForList(sql, idCliente);
            
            // ✅ Convertir fechas de cada factura
            for (Map<String, Object> factura : facturas) {
                if (factura.get("fecha_factu") instanceof java.sql.Date) {
                    java.sql.Date sqlDate = (java.sql.Date) factura.get("fecha_factu");
                    factura.put("fecha_factu", sqlDate.toLocalDate());
                }
                
                if (factura.get("hora_factu") instanceof java.sql.Time) {
                    java.sql.Time sqlTime = (java.sql.Time) factura.get("hora_factu");
                    factura.put("hora_factu", sqlTime.toLocalTime());
                }
            }
            
            System.out.println("✅ Facturas obtenidas y convertidas: " + facturas.size());
            return facturas;
            
        } catch (Exception e) {
            System.err.println("❌ Error al obtener facturas: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener facturas");
        }
    }
}