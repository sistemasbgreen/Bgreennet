package com.bgreenNet.bgreenNet.dto;

public class TicActividadEntradaDTO {
    private Integer id;
    private Integer idActividad;
    private Integer numeroMes;
    private Integer anio;
    private Integer mes;
    private String fechaProgramada;   // YYYY-MM-DD
    private Boolean validada;
    private String numeroEntrada;     // Ej: ES-15473
    private String fechaEntrada;      // YYYY-MM-DD
    private Integer cantidadEntrada;
    private String observaciones;
    private String usuarioValidacion;
    private String fechaValidacion;
    private String estadoEntrada;     // VALIDADA | PENDIENTE | VENCIDA | PROGRAMADA

    // Campos de contexto útiles para la vista de calendario / alertas
    private String servicio;
    private String tipoActividad;
    private String orden;
    private String solicitud;
    private Integer contratoMeses;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getIdActividad() { return idActividad; }
    public void setIdActividad(Integer idActividad) { this.idActividad = idActividad; }

    public Integer getNumeroMes() { return numeroMes; }
    public void setNumeroMes(Integer numeroMes) { this.numeroMes = numeroMes; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public Integer getMes() { return mes; }
    public void setMes(Integer mes) { this.mes = mes; }

    public String getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(String fechaProgramada) { this.fechaProgramada = fechaProgramada; }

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

    public String getFechaValidacion() { return fechaValidacion; }
    public void setFechaValidacion(String fechaValidacion) { this.fechaValidacion = fechaValidacion; }

    public String getEstadoEntrada() { return estadoEntrada; }
    public void setEstadoEntrada(String estadoEntrada) { this.estadoEntrada = estadoEntrada; }

    public String getServicio() { return servicio; }
    public void setServicio(String servicio) { this.servicio = servicio; }

    public String getTipoActividad() { return tipoActividad; }
    public void setTipoActividad(String tipoActividad) { this.tipoActividad = tipoActividad; }

    public String getOrden() { return orden; }
    public void setOrden(String orden) { this.orden = orden; }

    public String getSolicitud() { return solicitud; }
    public void setSolicitud(String solicitud) { this.solicitud = solicitud; }

    public Integer getContratoMeses() { return contratoMeses; }
    public void setContratoMeses(Integer contratoMeses) { this.contratoMeses = contratoMeses; }
}
