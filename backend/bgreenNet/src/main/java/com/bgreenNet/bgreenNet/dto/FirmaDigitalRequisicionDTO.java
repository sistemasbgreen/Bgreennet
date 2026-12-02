package com.bgreenNet.bgreenNet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO que representa el detalle de requisiciones internas, inventario, documento contable,
 * usuario solicitante y centro de costos en Siesa para la API de firmas digitales.
 */
public class FirmaDigitalRequisicionDTO {

    private String ubicacion;
    private BigDecimal costoUnd;
    private LocalDateTime fechaEntrega;
    private LocalDateTime fechaCreacion;
    private Integer concepto;
    private String motivo;
    private String unidad;
    private BigDecimal cant;
    private String bodega;
    private String empresa;
    private String nit;
    private String tipDoc;
    private Integer consecDoc;
    private String referencia;
    private String nota;
    private String usuarioCreacion;
    private String usuarioAprobacion;
    private String usuarioCumplido;
    private Integer estado;
    private String f120Id;
    private String descripcion;
    private String tipoDoc;
    private Integer consecDocuSdi;
    private String usuario;
    private String ceco;

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public BigDecimal getCostoUnd() {
        return costoUnd;
    }

    public void setCostoUnd(BigDecimal costoUnd) {
        this.costoUnd = costoUnd;
    }

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getConcepto() {
        return concepto;
    }

    public void setConcepto(Integer concepto) {
        this.concepto = concepto;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public BigDecimal getCant() {
        return cant;
    }

    public void setCant(BigDecimal cant) {
        this.cant = cant;
    }

    public String getBodega() {
        return bodega;
    }

    public void setBodega(String bodega) {
        this.bodega = bodega;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getTipDoc() {
        return tipDoc;
    }

    public void setTipDoc(String tipDoc) {
        this.tipDoc = tipDoc;
    }

    public Integer getConsecDoc() {
        return consecDoc;
    }

    public void setConsecDoc(Integer consecDoc) {
        this.consecDoc = consecDoc;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getNota() {
        return nota;
    }

    public void setNota(String nota) {
        this.nota = nota;
    }

    public String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public String getUsuarioAprobacion() {
        return usuarioAprobacion;
    }

    public void setUsuarioAprobacion(String usuarioAprobacion) {
        this.usuarioAprobacion = usuarioAprobacion;
    }

    public String getUsuarioCumplido() {
        return usuarioCumplido;
    }

    public void setUsuarioCumplido(String usuarioCumplido) {
        this.usuarioCumplido = usuarioCumplido;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public String getF120Id() {
        return f120Id;
    }

    public void setF120Id(String f120Id) {
        this.f120Id = f120Id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipoDoc() {
        return tipoDoc;
    }

    public void setTipoDoc(String tipoDoc) {
        this.tipoDoc = tipoDoc;
    }

    public Integer getConsecDocuSdi() {
        return consecDocuSdi;
    }

    public void setConsecDocuSdi(Integer consecDocuSdi) {
        this.consecDocuSdi = consecDocuSdi;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getCeco() {
        return ceco;
    }

    public void setCeco(String ceco) {
        this.ceco = ceco;
    }
}
