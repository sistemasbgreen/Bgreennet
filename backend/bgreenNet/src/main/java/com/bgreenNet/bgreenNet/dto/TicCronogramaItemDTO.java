package com.bgreenNet.bgreenNet.dto;

public class TicCronogramaItemDTO {
    private Integer id;
    private String tipoCronograma;   // TAREAS | DESARROLLO
    private String codigo;           // Ej: TAR-001 | DEV-001
    private String titulo;           // Nombre de la tarea o requerimiento
    private String faseModulo;       // Área/Categoría (Tareas) o Módulo/Sprint (Desarrollo)
    private String responsable;
    private String prioridad;        // BAJA | MEDIA | ALTA | CRITICA
    private String estado;           // PENDIENTE | EN_PROGRESO | EN_REVISION | COMPLETADO | BLOQUEADO
    private String fechaInicio;      // YYYY-MM-DD
    private String fechaFin;         // YYYY-MM-DD
    private Integer avance;          // 0..100
    private String observaciones;
    private Boolean activo;
    private String usuarioCreacion;
    private String fechaCreacion;
    private String fechaModificacion;
    private Integer duracionDias;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTipoCronograma() { return tipoCronograma; }
    public void setTipoCronograma(String tipoCronograma) { this.tipoCronograma = tipoCronograma; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getFaseModulo() { return faseModulo; }
    public void setFaseModulo(String faseModulo) { this.faseModulo = faseModulo; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public Integer getAvance() { return avance; }
    public void setAvance(Integer avance) { this.avance = avance; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getFechaModificacion() { return fechaModificacion; }
    public void setFechaModificacion(String fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public Integer getDuracionDias() { return duracionDias; }
    public void setDuracionDias(Integer duracionDias) { this.duracionDias = duracionDias; }
}
