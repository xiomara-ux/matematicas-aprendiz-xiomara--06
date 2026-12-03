package co.sena.adso.simulador.dto;

import java.math.BigDecimal;

public class LecturaRequest {

    private BigDecimal valor;
    private String escala;

    public LecturaRequest() {
    }

    public LecturaRequest(BigDecimal valor, String escala) {
        this.valor = valor;
        this.escala = escala;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getEscala() {
        return escala;
    }

    public void setEscala(String escala) {
        this.escala = escala;
    }
}
