package com.Proyecto.Paella.service.AdminSRV.InventarioSRV;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.Proyecto.Paella.DTO.Producto.MovimientoProductoDTO;
import Entity.Model.AdminMDL.InventarioMDL.MovimientoProducto;
import com.Proyecto.Paella.repository.adminRPS.inventarioRPS.MovimientoProductoRepository;
import com.Proyecto.Paella.service.AdminSRV.PersonasSRV.EmpleadoService;
import Entity.Model.Empleado;
import Entity.Model.AdminMDL.InventarioMDL.Producto;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MovimientoProductoService {

    @Autowired
    private MovimientoProductoRepository movimientoProductoRepository;
    
    @Autowired
    private ProductoService productoService; // Necesario para buscar y actualizar el producto
    
    @Autowired
    private EmpleadoService empleadoService; // Asumo que tienes este servicio

    /**
     * Procesa y registra un nuevo movimiento de inventario.
     * Es transaccional porque afecta dos tablas: MovimientoProducto y Producto.
     *
     * @param dto Datos del movimiento desde el formulario.
     * @return El MovimientoProducto creado.
     * @throws RuntimeException Si el Producto o el Empleado no son encontrados.
     */
    @Transactional
    public MovimientoProducto registrarMovimiento(MovimientoProductoDTO dto) {
        
        // 1. Obtener entidades relacionadas
        Producto producto = productoService.buscarPorId(dto.getId_producto_fk())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + dto.getId_producto_fk()));

        // Asumiendo que EmpleadoService tiene un método buscarPorId
        Empleado empleado = empleadoService.buscarPorId(dto.getId_empleado_fk())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + dto.getId_empleado_fk()));
        
        // 2. Crear y configurar el nuevo Movimiento
        MovimientoProducto movimiento = new MovimientoProducto();
        movimiento.setProducto(producto);
        movimiento.setEmpleado(empleado);
        movimiento.setCantidad(dto.getCantidad());
        movimiento.setTipoMovimiento(dto.getTipoMovimiento().toUpperCase()); // ENTRADA o SALIDA
        movimiento.setObservacion(dto.getObservacion());
        // Parsear fecha de String a LocalDateTime
        if (dto.getFechaMovimiento() != null && !dto.getFechaMovimiento().isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(dto.getFechaMovimiento(), DateTimeFormatter.ISO_DATE);
                movimiento.setFechaMovimiento(date.atStartOfDay());
            } catch (Exception ex) {
                movimiento.setFechaMovimiento(LocalDateTime.now());
            }
        } else {
            movimiento.setFechaMovimiento(LocalDateTime.now());
        }
        
        // 3. **Actualizar la cantidad de Producto en inventario**
        int cantidadMovimiento = dto.getCantidad();
        int stockActual = producto.getCant_produ();
        int nuevoStock;
        
        if ("ENTRADA".equals(movimiento.getTipoMovimiento())) {
            nuevoStock = stockActual + cantidadMovimiento;
        } else if ("SALIDA".equals(movimiento.getTipoMovimiento())) {
            if (stockActual < cantidadMovimiento) {
                throw new RuntimeException("No hay suficiente stock para la salida. Stock actual: " + stockActual);
            }
            nuevoStock = stockActual - cantidadMovimiento;
        } else {
            throw new RuntimeException("Tipo de movimiento desconocido: " + dto.getTipoMovimiento());
        }

        producto.setCant_produ(nuevoStock);
        productoService.guardar(producto); // Actualiza la entidad Producto en BD
        
        // 4. Guardar el registro del Movimiento
        return movimientoProductoRepository.save(movimiento);
    }

    public List<MovimientoProducto> listarTodos() {
        return movimientoProductoRepository.findAll();
    }
}
