package com.bgreenNet.bgreenNet.dto;

public class TicValidarEntradaRequest {
    private Boolean validada;
    private String numeroEntrada;
    private String fechaEntrada;      // YYYY-MM-DD
    private Integer cantidadEntrada;
    private String observaciones;
    private String usuarioValidacion;

    public Boolean getValidada() { return validada; }
    public void setValidada(Boolean validada) { this.validada = validada; }

    public String getNumeroEntrada() { return numeroEntrada; }
    public void setNumeroEntrada(String numeroEntrada) { this.numeroEntrada = numeroEntrada; }

    public String getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(String fechaEntrada) { this.fechaEntrada = fechaEntrada; }

    public Integer getCantidadEntrada() { return cantidadEntrada; }
    public void setCantidadEntrada(Integer cantidadEntrada) { this.cantidadEntrada = cantidadEntrada; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getUsuarioValidacion() { return usuarioValidacion; }
    public void setUsuarioValidacion(String usuarioValidacion) { this.usuarioValidacion = usuarioValidacion; }
}
