package com.Proyecto.Paella.DTO;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class FacturaDTO {
    // Datos de la factura
    private Integer idFactuPk;
    private LocalDate fechaFactu;
    private LocalTime horaFactu;
    private Double totalFactu;
    private Integer idClienFactuFk;
    private Integer idPedidoFactuFk;
    
    // Datos del pago
    private Integer idMetPagoFk;
    private Double montoPago;
    private String estadoPago;
    
    // Referencia general (para transferencias, efecty, etc.)
    private String referenciaPago;
    
    // Campos específicos de Nequi
    private String nequiTelefono;
    private String nequiReferencia;
    
    // Campos específicos de Tarjeta
    private String tarjetaNumero;
    private String tarjetaNombre;
    private String tarjetaVencimiento;
    private String tarjetaCvv;
    
    // Constructor vacío
    public FacturaDTO() {
        this.fechaFactu = LocalDate.now();
        this.horaFactu = LocalTime.now();
        this.estadoPago = "completado";
    }
}