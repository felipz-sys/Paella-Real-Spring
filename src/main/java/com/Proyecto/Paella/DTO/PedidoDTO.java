package com.Proyecto.Paella.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

public class PedidoDTO {
    
    // Tipo de pedido
    private String tipoPedido; // "domicilio" o "evento"
    
    // Datos DOMICILIO
    private String direcDomi;
    private Integer idBarrioDomiFk;
    private LocalDate fechaDomi;
    private LocalTime horaEntregaDomi;
    
    // Datos EVENTO
    private String nomEvento;
    private LocalDate fechaEvento;
    private Integer cantInviEvento;
    private LocalTime horaInicioEvento;
    private LocalTime horaFinEvento;
    private String ubiEvento;
    private Integer idTipoEventoFk;
    private Integer idMesaEventoFk;
    
    // Constructores
    public PedidoDTO() {
    }
    
    // Getters y Setters
    public String getTipoPedido() {
        return tipoPedido;
    }
    
    public void setTipoPedido(String tipoPedido) {
        this.tipoPedido = tipoPedido;
    }
    
    public String getDirecDomi() {
        return direcDomi;
    }
    
    public void setDirecDomi(String direcDomi) {
        this.direcDomi = direcDomi;
    }
    
    public Integer getIdBarrioDomiFk() {
        return idBarrioDomiFk;
    }
    
    public void setIdBarrioDomiFk(Integer idBarrioDomiFk) {
        this.idBarrioDomiFk = idBarrioDomiFk;
    }
    
    public LocalDate getFechaDomi() {
        return fechaDomi;
    }
    
    public void setFechaDomi(LocalDate fechaDomi) {
        this.fechaDomi = fechaDomi;
    }
    
    public LocalTime getHoraEntregaDomi() {
        return horaEntregaDomi;
    }
    
    public void setHoraEntregaDomi(LocalTime horaEntregaDomi) {
        this.horaEntregaDomi = horaEntregaDomi;
    }
    
    public String getNomEvento() {
        return nomEvento;
    }
    
    public void setNomEvento(String nomEvento) {
        this.nomEvento = nomEvento;
    }
    
    public LocalDate getFechaEvento() {
        return fechaEvento;
    }
    
    public void setFechaEvento(LocalDate fechaEvento) {
        this.fechaEvento = fechaEvento;
    }
    
    public Integer getCantInviEvento() {
        return cantInviEvento;
    }
    
    public void setCantInviEvento(Integer cantInviEvento) {
        this.cantInviEvento = cantInviEvento;
    }
    
    public LocalTime getHoraInicioEvento() {
        return horaInicioEvento;
    }
    
    public void setHoraInicioEvento(LocalTime horaInicioEvento) {
        this.horaInicioEvento = horaInicioEvento;
    }
    
    public LocalTime getHoraFinEvento() {
        return horaFinEvento;
    }
    
    public void setHoraFinEvento(LocalTime horaFinEvento) {
        this.horaFinEvento = horaFinEvento;
    }
    
    public String getUbiEvento() {
        return ubiEvento;
    }
    
    public void setUbiEvento(String ubiEvento) {
        this.ubiEvento = ubiEvento;
    }
    
    public Integer getIdTipoEventoFk() {
        return idTipoEventoFk;
    }
    
    public void setIdTipoEventoFk(Integer idTipoEventoFk) {
        this.idTipoEventoFk = idTipoEventoFk;
    }
    
    public Integer getIdMesaEventoFk() {
        return idMesaEventoFk;
    }
    
    public void setIdMesaEventoFk(Integer idMesaEventoFk) {
        this.idMesaEventoFk = idMesaEventoFk;
    }
}