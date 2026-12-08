package com.bgreenNet.bgreenNet.dto;

import java.util.ArrayList;
import java.util.List;

public class TicActividadDTO {
    private Integer id;
    private Integer consecutivo;      // Columna #
    private String servicio;          // Nombre del servicio (ej: Internet Principal)
    private String tipoActividad;     // RECURRENTE | ONE_OFF
    private String categoria;         // Conectividad, Licenciamiento, Infraestructura, Soporte, etc.
    private Integer contratoMeses;    // Contrato (Meses)
    private String solicitud;         // Solicitud (ej: 3807)
    private Integer cantidades;       // Cantidades contratadas
    private String fechaSs;           // Fecha SS (YYYY-MM-DD)
    private String orden;             // Orden (ej: ODS - 9860)
    private String fechaInicio;       // Fecha inicio para proyectar meses en calendario (YYYY-MM-DD)
    private Integer diaCorte;         // Día del mes de control/validación (1-28)
    private String ultimaEntrada;     // Última entrada (ej: ES-15473)
    private String fechaUltEs;        // Fecha ult ES (YYYY-MM-DD)
    private Integer cantPendiente;    // Cant. pendiente
    private String observaciones;     // Observaciones
    private String estado;            // ACTIVO | COMPLETADO | PAUSADO | CANCELADO
    private Boolean activo;
    private String usuarioCreacion;
    private String fechaCreacion;
    private String fechaModificacion;

    // Métricas calculadas
    private Integer entradasValidadas;
    private Integer entradasPendientes;
    private Integer entradasVencidas;
    private Integer porcentajeAvance;

    private List<TicActividadEntradaDTO> entradas = new ArrayList<>();

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getConsecutivo() { return consecutivo; }
    public void setConsecutivo(Integer consecutivo) { this.consecutivo = consecutivo; }

    public String getServicio() { return servicio; }
    public void setServicio(String servicio) { this.servicio = servicio; }

    public String getTipoActividad() { return tipoActividad; }
    public void setTipoActividad(String tipoActividad) { this.tipoActividad = tipoActividad; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Integer getContratoMeses() { return contratoMeses; }
    public void setContratoMeses(Integer contratoMeses) { this.contratoMeses = contratoMeses; }

    public String getSolicitud() { return solicitud; }
    public void setSolicitud(String solicitud) { this.solicitud = solicitud; }

    public Integer getCantidades() { return cantidades; }
    public void setCantidades(Integer cantidades) { this.cantidades = cantidades; }

    public String getFechaSs() { return fechaSs; }
    public void setFechaSs(String fechaSs) { this.fechaSs = fechaSs; }

    public String getOrden() { return orden; }
    public void setOrden(String orden) { this.orden = orden; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public Integer getDiaCorte() { return diaCorte; }
    public void setDiaCorte(Integer diaCorte) { this.diaCorte = diaCorte; }

    public String getUltimaEntrada() { return ultimaEntrada; }
    public void setUltimaEntrada(String ultimaEntrada) { this.ultimaEntrada = ultimaEntrada; }

    public String getFechaUltEs() { return fechaUltEs; }
    public void setFechaUltEs(String fechaUltEs) { this.fechaUltEs = fechaUltEs; }

    public Integer getCantPendiente() { return cantPendiente; }
    public void setCantPendiente(Integer cantPendiente) { this.cantPendiente = cantPendiente; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(String fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public Integer getEntradasValidadas() { return entradasValidadas; }
    public void setEntradasValidadas(Integer entradasValidadas) { this.entradasValidadas = entradasValidadas; }

    public Integer getEntradasPendientes() { return entradasPendientes; }
    public void setEntradasPendientes(Integer entradasPendientes) { this.entradasPendientes = entradasPendientes; }

    public Integer getEntradasVencidas() { return entradasVencidas; }
    public void setEntradasVencidas(Integer entradasVencidas) { this.entradasVencidas = entradasVencidas; }

    public Integer getPorcentajeAvance() { return porcentajeAvance; }
    public void setPorcentajeAvance(Integer porcentajeAvance) { this.porcentajeAvance = porcentajeAvance; }

    public List<TicActividadEntradaDTO> getEntradas() { return entradas; }
    public void setEntradas(List<TicActividadEntradaDTO> entradas) { this.entradas = entradas; }
}
