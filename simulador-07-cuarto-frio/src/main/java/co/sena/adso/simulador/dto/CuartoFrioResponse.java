package co.sena.adso.simulador.dto;

import java.math.BigDecimal;

public class CuartoFrioResponse {

    private BigDecimal promedioC;
    private long alertas;
    private String estado;

    public CuartoFrioResponse() {
    }

    public CuartoFrioResponse(BigDecimal promedioC, long alertas, String estado) {
        this.promedioC = promedioC;
        this.alertas = alertas;
        this.estado = estado;
    }

    public BigDecimal getPromedioC() {
        return promedioC;
    }

    public void setPromedioC(BigDecimal promedioC) {
        this.promedioC = promedioC;
    }

    public long getAlertas() {
        return alertas;
    }

    public void setAlertas(long alertas) {
        this.alertas = alertas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
