package com.Proyecto.Paella.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class PublicDebugController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Endpoint de diagnóstico público: devuelve conteo y últimas filas de `eventos`, `pedidos`, `facturas`
     */
    @GetMapping("/eventos")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> debugEventos() {
        Map<String, Object> resp = new HashMap<>();
        try {
            // Conteo de eventos
            Integer countEventos = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM eventos", Integer.class);
            resp.put("count_eventos", countEventos != null ? countEventos : 0);

            // Últimas filas de eventos
            List<Map<String, Object>> eventosRows = jdbcTemplate.queryForList(
                "SELECT * FROM eventos ORDER BY id_evento_pk DESC LIMIT 5"
            );
            resp.put("eventos_ultimas_5", eventosRows);

            // Conteo de pedidos
            Integer countPedidos = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedidos", Integer.class);
            resp.put("count_pedidos", countPedidos != null ? countPedidos : 0);

            // Últimas filas de pedidos
            List<Map<String, Object>> pedidosRows = jdbcTemplate.queryForList(
                "SELECT id_pedido_pk, fecha_pedido, estado_pedido, tipo_pedido, total_pedido, id_clien_pedido_fk FROM pedidos ORDER BY id_pedido_pk DESC LIMIT 5"
            );
            resp.put("pedidos_ultimas_5", pedidosRows);

            // Conteo de facturas
            Integer countFacturas = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM facturas", Integer.class);
            resp.put("count_facturas", countFacturas != null ? countFacturas : 0);

            // Últimas filas de facturas
            List<Map<String, Object>> facturasRows = jdbcTemplate.queryForList(
                "SELECT id_factu_pk, fecha_factu, total_factu, id_clien_factu_fk, id_pedido_factu_fk FROM facturas ORDER BY id_factu_pk DESC LIMIT 5"
            );
            resp.put("facturas_ultimas_5", facturasRows);

            System.out.println("🔎 Debug público - eventos=" + countEventos + ", pedidos=" + countPedidos + ", facturas=" + countFacturas);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            System.err.println("❌ Error debug: " + e.getMessage());
            e.printStackTrace();
            resp.put("error", e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }

    /**
     * Endpoint para ver última inserción en cada tabla (para diagnóstico)
     */
    @GetMapping("/last-inserts")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> lastInserts() {
        Map<String, Object> resp = new HashMap<>();
        try {
            // Última fila en eventos
            List<Map<String, Object>> lastEvento = jdbcTemplate.queryForList(
                "SELECT * FROM eventos ORDER BY id_evento_pk DESC LIMIT 1"
            );
            resp.put("last_evento", lastEvento.isEmpty() ? "SIN EVENTOS" : lastEvento.get(0));

            // Última fila en pedidos
            List<Map<String, Object>> lastPedido = jdbcTemplate.queryForList(
                "SELECT * FROM pedidos ORDER BY id_pedido_pk DESC LIMIT 1"
            );
            resp.put("last_pedido", lastPedido.isEmpty() ? "SIN PEDIDOS" : lastPedido.get(0));

            // Última fila en facturas
            List<Map<String, Object>> lastFactura = jdbcTemplate.queryForList(
                "SELECT * FROM facturas ORDER BY id_factu_pk DESC LIMIT 1"
            );
            resp.put("last_factura", lastFactura.isEmpty() ? "SIN FACTURAS" : lastFactura.get(0));

            System.out.println("✅ Debug last inserts ejecutado");
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            System.err.println("❌ Error last inserts: " + e.getMessage());
            resp.put("error", e.getMessage());
            return ResponseEntity.status(500).body(resp);
        }
    }
}
