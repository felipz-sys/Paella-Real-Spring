package com.Proyecto.Paella.controller.Admin.Pedido;

import com.Proyecto.Paella.service.Clientes.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/admin/pedido/domicilio")
public class DomicilioController {

	@Autowired
	private PedidoService pedidoService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	// Lista de domicilios (vista para admin)
	@GetMapping("/lista")
	public String listaDomiciliosAdmin(Model model) {
		try {
			// Obtener pedidos listos con domicilio
			List<Map<String, Object>> domicilios = pedidoService.obtenerPedidosListosDomicilio();
			model.addAttribute("domicilios", domicilios);
			System.out.println("✅ Domicilios cargados: " + domicilios.size());
			// Imprimir detalle breve de cada domicilio para depuración
			for (Map<String, Object> d : domicilios) {
				Object idDomi = d.get("id_domi_pk");
				Object idPedido = d.get("id_pedido_pk");
				Object cliente = d.get("nom_clien");
				System.out.println("   -> domicilio id_domi_pk=" + idDomi + ", id_pedido_pk=" + idPedido + ", cliente=" + cliente);
			}
		} catch (Exception e) {
			System.err.println("❌ Error al cargar domicilios: " + e.getMessage());
			e.printStackTrace();
		}
		return "admin/pedido/tabla-domicilio";
	}

	// Ver detalle de un domicilio específico
	@GetMapping("/detalle/{idDomicilio}")
	public String detalleDomicilioAdmin(@PathVariable Integer idDomicilio, Model model) {
		try {
			System.out.println("🔵 Obteniendo detalles del domicilio: " + idDomicilio);

			// Obtener datos del domicilio y pedido
			String sqlDomicilio = """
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
			f.id_factu_pk,
			f.total_factu,
			mp.tipo_met_pago as nombre_metodo_pago,
			(p.total_pedido + 5000) as total_con_domicilio
			FROM domicilios d
			INNER JOIN pedidos p ON d.id_pedido_domi_fk = p.id_pedido_pk
			INNER JOIN clientes c ON p.id_clien_pedido_fk = c.id_clien_pk
			LEFT JOIN barrios b ON d.id_barrio_domi_fk = b.id_barrio_pk
			LEFT JOIN facturas f ON p.id_pedido_pk = f.id_pedido_factu_fk
			LEFT JOIN pagos pg ON f.id_factu_pk = pg.id_factu_pago_fk
			LEFT JOIN metodos_pagos mp ON pg.id_met_pago_fk = mp.id_met_pago_pk
			WHERE d.id_domi_pk = ? OR p.id_pedido_pk = ?
			""";

			// Usar queryForList para evitar excepciones cuando no hay filas
			List<Map<String, Object>> domicilioRows = jdbcTemplate.queryForList(sqlDomicilio, idDomicilio, idDomicilio);
			if (domicilioRows.isEmpty()) {
				System.err.println("⚠️ No se encontró domicilio ni pedido con id=" + idDomicilio);
				// Intentar tomar los datos desde la lista ya cargada por el servicio como último recurso
				try {
					List<Map<String, Object>> lista = pedidoService.obtenerPedidosListosDomicilio();
					System.out.println("ℹ️ Intentando fallback usando la lista de domicilios (size=" + lista.size() + ")");
					Map<String, Object> encontrado = null;
					for (Map<String, Object> m : lista) {
						Object idD = m.get("id_domi_pk");
						Object idP = m.get("id_pedido_pk");
						if (idD != null && idD.toString().equals(String.valueOf(idDomicilio))) { encontrado = m; break; }
						if (idP != null && idP.toString().equals(String.valueOf(idDomicilio))) { encontrado = m; break; }
					}
					if (encontrado != null) {
						model.addAttribute("domicilio", encontrado);
						Integer idPedidoFallback = encontrado.get("id_pedido_pk") == null ? null : ((Number) encontrado.get("id_pedido_pk")).intValue();
						if (idPedidoFallback != null) {
							String sqlItemsAlt2 = """
								SELECT 
									dpm.id_detalle_pedido_menu_pk,
									dpm.cant_detalle_pedi_menu as cantidad,
									dpm.precio_detalle_pedi_menu as precio_unitario,
									dpm.subtotal_detalle_pedi_menu as subtotal,
									m.nom_menu,
									m.des_menu
								FROM detalles_pedidos_menus dpm
								INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk
								WHERE dpm.id_pedido_menu_fk = ?
								ORDER BY dpm.id_detalle_pedido_menu_pk
							""";
							List<Map<String, Object>> itemsF = jdbcTemplate.queryForList(sqlItemsAlt2, idPedidoFallback);
							model.addAttribute("items", itemsF);
							System.out.println("✅ Items cargados (fallback). Count: " + itemsF.size());
						} else {
							model.addAttribute("items", List.of());
						}
						return "admin/pedido/detalle-domicilio";
					}
				} catch (Exception exFallback) {
					System.err.println("❌ Error en fallback de domicilio: " + exFallback.getMessage());
					exFallback.printStackTrace();
				}

				model.addAttribute("domicilio", null);
				model.addAttribute("items", List.of());
				System.out.println("ℹ️ No se encontró domicilio ni pedido alternativo. Volviendo vista con mensaje.");
				return "admin/pedido/detalle-domicilio";
			} else {
				Map<String, Object> domicilio = domicilioRows.get(0);
				model.addAttribute("domicilio", domicilio);
				System.out.println("✅ Domicilio encontrado con datos:");
				domicilio.forEach((key, value) -> System.out.println("   " + key + " = " + value));

				// Obtener items del pedido
				Integer idPedido = domicilio.get("id_pedido_pk") == null ? null : ((Number) domicilio.get("id_pedido_pk")).intValue();
				if (idPedido == null) {
					model.addAttribute("items", List.of());
					System.out.println("⚠️ El registro no contiene id_pedido_pk, no se cargarán items.");
					return "admin/pedido/detalle-domicilio";
				}
				String sqlItems = """
					SELECT 
						dpm.id_detalle_pedido_menu_pk,
						dpm.cant_detalle_pedi_menu as cantidad,
						dpm.precio_detalle_pedi_menu as precio_unitario,
						dpm.subtotal_detalle_pedi_menu as subtotal,
						m.nom_menu,
						m.des_menu
					FROM detalles_pedidos_menus dpm
					INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk
					WHERE dpm.id_pedido_menu_fk = ?
					ORDER BY dpm.id_detalle_pedido_menu_pk
				""";
				List<Map<String, Object>> items = jdbcTemplate.queryForList(sqlItems, idPedido);
				model.addAttribute("items", items);
				System.out.println("✅ Detalles cargados correctamente. Items: " + items.size());
			}

		} catch (Exception e) {
			System.err.println("❌ Error al cargar detalles: " + e.getMessage());
			e.printStackTrace();
		}
		return "admin/pedido/detalle-domicilio";
	}

	// Endpoint para actualizar el estado del domicilio
	@PostMapping("/actualizar-estado")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> actualizarEstadoDomicilio(@RequestBody Map<String, String> request) {
		Map<String, Object> response = new HashMap<>();
		
		try {
			Integer idDomicilio = Integer.parseInt(request.get("idDomicilio"));
			String nuevoEstado = request.get("nuevoEstado");
			
			System.out.println("🔄 Actualizando estado del domicilio " + idDomicilio + " a: " + nuevoEstado);
			
			// Validar que el estado sea válido
			if (!nuevoEstado.equals("pendiente") && !nuevoEstado.equals("en-camino") && !nuevoEstado.equals("entregado")) {
				response.put("success", false);
				response.put("message", "Estado inválido. Los estados válidos son: pendiente, en-camino, entregado");
				return ResponseEntity.badRequest().body(response);
			}
			
			// Actualizar el estado en la base de datos
			String sqlUpdate = "UPDATE domicilios SET estado_domi = ? WHERE id_domi_pk = ?";
			int rowsAffected = jdbcTemplate.update(sqlUpdate, nuevoEstado, idDomicilio);
			
			if (rowsAffected > 0) {
				System.out.println("✅ Estado del domicilio actualizado correctamente");
				response.put("success", true);
				response.put("message", "Estado del domicilio actualizado correctamente");
				response.put("newStatus", nuevoEstado);
			} else {
				System.err.println("❌ No se encontró domicilio con id=" + idDomicilio);
				response.put("success", false);
				response.put("message", "No se encontró el domicilio especificado");
			}
			
		} catch (NumberFormatException e) {
			System.err.println("❌ Error al parsear ID del domicilio: " + e.getMessage());
			response.put("success", false);
			response.put("message", "ID de domicilio inválido");
		} catch (Exception e) {
			System.err.println("❌ Error al actualizar estado: " + e.getMessage());
			e.printStackTrace();
			response.put("success", false);
			response.put("message", "Error al actualizar el estado: " + e.getMessage());
		}
		
		return ResponseEntity.ok(response);
	}
}