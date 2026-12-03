package co.sena.adso.longitud.dto;

import java.math.BigDecimal;

public class MedidaRequest {

    private BigDecimal valor;
    private String unidad;

    public MedidaRequest() {
    }

    public MedidaRequest(BigDecimal valor, String unidad) {
        this.valor = valor;
        this.unidad = unidad;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }
}
