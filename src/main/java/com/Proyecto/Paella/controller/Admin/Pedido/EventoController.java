package com.Proyecto.Paella.controller.Admin.Pedido;

import com.Proyecto.Paella.service.Clientes.EventoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/pedido/evento")
public class EventoController {

	@Autowired
	private EventoService eventoService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	// Lista de eventos (vista para admin)
	@GetMapping("/lista")
	public String listaEventosAdmin(Model model) {
		try {
			System.out.println("📋 Cargando lista de eventos para admin...");
			List<Map<String, Object>> eventos = eventoService.obtenerTodosLosEventos();
			model.addAttribute("eventos", eventos);
			System.out.println("✅ Total de eventos cargados: " + eventos.size());
		} catch (Exception e) {
			System.err.println("❌ Error al cargar eventos: " + e.getMessage());
			e.printStackTrace();
		}
		return "admin/pedido/tabla-evento";
	}

	// Ver detalle de un evento
	@GetMapping("/detalle/{idEvento}")
	public String detalleEventoAdmin(@PathVariable Integer idEvento, Model model) {
		try {
			System.out.println("🔵 Obteniendo detalles del evento: " + idEvento);
			
			Map<String, Object> evento = eventoService.obtenerEventoCompleto(idEvento);
			
			if (evento == null) {
				System.err.println("⚠️ No se encontró el evento con id=" + idEvento);
				model.addAttribute("evento", null);
				return "admin/pedido/detalle-evento";
			}
			
			model.addAttribute("evento", evento);
			System.out.println("✅ Evento cargado exitosamente");
			evento.forEach((key, value) -> System.out.println("   " + key + " = " + value));
			
		} catch (Exception e) {
			System.err.println("❌ Error al cargar detalles: " + e.getMessage());
			e.printStackTrace();
		}
		return "admin/pedido/detalle-evento";
	}

	// Endpoint para actualizar el estado de un evento
	@PostMapping("/actualizar-estado")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> actualizarEstadoEvento(@RequestBody Map<String, String> request) {
		Map<String, Object> response = new HashMap<>();
		
		try {
			Integer idEvento = Integer.parseInt(request.get("idEvento"));
			String nuevoEstado = request.get("nuevoEstado");
			
			System.out.println("🔄 Actualizando estado del evento " + idEvento + " a: " + nuevoEstado);
			
			// Validar estados
			if (!nuevoEstado.equals("pendiente") && !nuevoEstado.equals("en revisión") 
				&& !nuevoEstado.equals("aprobado") && !nuevoEstado.equals("rechazado")
				&& !nuevoEstado.equals("programado") && !nuevoEstado.equals("en progreso")
				&& !nuevoEstado.equals("finalizado") && !nuevoEstado.equals("cancelado")) {
				response.put("success", false);
				response.put("message", "Estado inválido");
				return ResponseEntity.badRequest().body(response);
			}
			
			if (eventoService.actualizarEstadoEvento(idEvento, nuevoEstado)) {
				response.put("success", true);
				response.put("message", "Estado del evento actualizado correctamente");
				response.put("newStatus", nuevoEstado);
			} else {
				response.put("success", false);
				response.put("message", "No se encontró el evento");
			}
			
		} catch (Exception e) {
			System.err.println("❌ Error al actualizar estado: " + e.getMessage());
			response.put("success", false);
			response.put("message", "Error: " + e.getMessage());
		}
		
		return ResponseEntity.ok(response);
	}

	// Endpoint de diagnóstico: devuelve conteo y últimas filas de la tabla `eventos`
	@GetMapping("/debug")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> debugEventos() {
		Map<String, Object> resp = new HashMap<>();
		try {
			Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM eventos", Integer.class);
			resp.put("count", count != null ? count : 0);

			List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM eventos ORDER BY id_evento_pk DESC LIMIT 20");
			resp.put("rows", rows);

			System.out.println("🔎 Debug eventos - count=" + resp.get("count") + ", rowsFetched=" + rows.size());
			return ResponseEntity.ok(resp);
		} catch (Exception e) {
			System.err.println("❌ Error debug eventos: " + e.getMessage());
			resp.put("error", e.getMessage());
			return ResponseEntity.status(500).body(resp);
		}
	}
}
