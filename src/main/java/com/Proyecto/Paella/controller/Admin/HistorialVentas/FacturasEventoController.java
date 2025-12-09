package com.Proyecto.Paella.controller.Admin.HistorialVentas;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.Proyecto.Paella.service.Clientes.FacturaService;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

@Controller
@RequestMapping("/admin/factura/evento")
public class FacturasEventoController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FacturaService facturaService;

    @GetMapping("/lista")
    public String listaFacturasEvento(Model model) {
        try {
            String sql = """
                SELECT 
                    f.id_factu_pk,
                    f.fecha_factu,
                    f.hora_factu,
                    f.total_factu,
                    p.id_pedido_pk AS pedido_id,
                    p.tipo_pedido,
                    p.estado_pedido,
                    c.nom_clien,
                    c.apellido_clien,
                    e.id_evento_pk AS evento_id,
                    e.nom_evento,
                    e.ubi_evento,
                    e.cant_invi_evento,
                    te.nom_tipo_evento,
                    mp.tipo_met_pago AS metodo_pago_factu,
                    pg.estado_pago AS estado_pago_factu
                FROM facturas f
                INNER JOIN pedidos p ON f.id_pedido_factu_fk = p.id_pedido_pk
                INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk
                LEFT JOIN eventos e ON p.id_pedido_pk = e.id_pedido_evento_fk
                LEFT JOIN tipos_eventos te ON e.id_tipo_evento_fk = te.id_tipo_evento_pk
                LEFT JOIN pagos pg ON pg.id_factu_pago_fk = f.id_factu_pk
                LEFT JOIN metodos_pagos mp ON pg.id_met_pago_fk = mp.id_met_pago_pk
                WHERE p.tipo_pedido = 'evento'
                ORDER BY f.fecha_factu DESC, f.hora_factu DESC
            """;

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            List<Map<String, Object>> facturas = new ArrayList<>();

            for (Map<String, Object> r : rows) {
                Map<String, Object> factura = new HashMap<>();
                factura.put("id", r.get("id_factu_pk"));
                factura.put("fecha_factu", r.get("fecha_factu"));
                factura.put("hora_factu", r.get("hora_factu"));
                factura.put("total_factu", r.get("total_factu"));
                factura.put("metodo_pago_factu", r.get("metodo_pago_factu"));
                factura.put("estado_pago_factu", r.get("estado_pago_factu"));

                Map<String, Object> pedido = new HashMap<>();
                pedido.put("id", r.get("pedido_id"));
                pedido.put("tipo_pedido", r.get("tipo_pedido"));
                pedido.put("estado_pedido", r.get("estado_pedido"));

                Map<String, Object> cliente = new HashMap<>();
                cliente.put("nom_clien", r.get("nom_clien"));
                cliente.put("apellido_clien", r.get("apellido_clien"));

                Map<String, Object> evento = new HashMap<>();
                evento.put("id_evento_pk", r.get("evento_id"));
                evento.put("nom_evento", r.get("nom_evento"));
                evento.put("tipo_evento", r.get("nom_tipo_evento"));
                evento.put("ubicacion_evento", r.get("ubi_evento"));
                evento.put("num_invitados", r.get("cant_invi_evento"));

                pedido.put("cliente", cliente);
                pedido.put("evento", evento);
                factura.put("pedido", pedido);

                facturas.add(factura);
            }

            model.addAttribute("facturas", facturas);
            System.out.println("✅ Facturas evento cargadas: " + facturas.size());

        } catch (Exception e) {
            System.err.println("❌ Error al cargar facturas evento: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("facturas", List.of());
        }

        return "admin/factura/tabla-factura-evento";
    }

    @GetMapping("/detalle/{id}")
    public String detalleFacturaEvento(@PathVariable Integer id, Model model) {
        try {
            System.out.println("🔵 Cargando detalle de factura evento id=" + id);
            Map<String, Object> factura = facturaService.obtenerFacturaCompleta(id);
            if (factura == null) {
                System.err.println("⚠️ No se encontró factura con id=" + id);
                model.addAttribute("factura", null);
            } else {
                model.addAttribute("factura", factura);
                System.out.println("✅ Factura cargada: " + factura.get("id_factu_pk"));
            }
        } catch (Exception e) {
            System.err.println("❌ Error al obtener detalle de factura: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("factura", null);
        }
        return "admin/factura/detalle-factura-evento";
    }
}
