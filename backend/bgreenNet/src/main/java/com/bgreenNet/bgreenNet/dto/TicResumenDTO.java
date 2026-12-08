package com.bgreenNet.bgreenNet.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TicResumenDTO {
    private int totalActividades;
    private int totalRecurrentes;
    private int totalOneOff;
    private int actividadesCompletadas;
    private int actividadesActivas;
    private int entradasMesProgramadas;
    private int entradasMesValidadas;
    private int entradasMesPendientes;
    private int entradasVencidasTotal;
    private int totalCantidadPendiente;
    private int porcentajeCumplimientoMes;
    private List<Map<String, Object>> cumplimientoMensual = new ArrayList<>();

    public int getTotalActividades() { return totalActividades; }
    public void setTotalActividades(int totalActividades) { this.totalActividades = totalActividades; }

    public int getTotalRecurrentes() { return totalRecurrentes; }
    public void setTotalRecurrentes(int totalRecurrentes) { this.totalRecurrentes = totalRecurrentes; }

    public int getTotalOneOff() { return totalOneOff; }
    public void setTotalOneOff(int totalOneOff) { this.totalOneOff = totalOneOff; }

    public int getActividadesCompletadas() { return actividadesCompletadas; }
    public void setActividadesCompletadas(int actividadesCompletadas) { this.actividadesCompletadas = actividadesCompletadas; }

    public int getActividadesActivas() { return actividadesActivas; }
    public void setActividadesActivas(int actividadesActivas) { this.actividadesActivas = actividadesActivas; }

    public int getEntradasMesProgramadas() { return entradasMesProgramadas; }
    public void setEntradasMesProgramadas(int entradasMesProgramadas) { this.entradasMesProgramadas = entradasMesProgramadas; }

    public int getEntradasMesValidadas() { return entradasMesValidadas; }
    public void setEntradasMesValidadas(int entradasMesValidadas) { this.entradasMesValidadas = entradasMesValidadas; }

    public int getEntradasMesPendientes() { return entradasMesPendientes; }
    public void setEntradasMesPendientes(int entradasMesPendientes) { this.entradasMesPendientes = entradasMesPendientes; }

    public int getEntradasVencidasTotal() { return entradasVencidasTotal; }
    public void setEntradasVencidasTotal(int entradasVencidasTotal) { this.entradasVencidasTotal = entradasVencidasTotal; }

    public int getTotalCantidadPendiente() { return totalCantidadPendiente; }
    public void setTotalCantidadPendiente(int totalCantidadPendiente) { this.totalCantidadPendiente = totalCantidadPendiente; }

    public int getPorcentajeCumplimientoMes() { return porcentajeCumplimientoMes; }
    public void setPorcentajeCumplimientoMes(int porcentajeCumplimientoMes) { this.porcentajeCumplimientoMes = porcentajeCumplimientoMes; }

    public List<Map<String, Object>> getCumplimientoMensual() { return cumplimientoMensual; }
    public void setCumplimientoMensual(List<Map<String, Object>> cumplimientoMensual) { this.cumplimientoMensual = cumplimientoMensual; }
}
