package co.sena.adso.simulador.dto;

import java.math.BigDecimal;

public class TemperaturaConvertirRequest {

    private BigDecimal valor;
    private String de;
    private String a;

    public TemperaturaConvertirRequest() {
    }

    public TemperaturaConvertirRequest(BigDecimal valor, String de, String a) {
        this.valor = valor;
        this.de = de;
        this.a = a;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getDe() {
        return de;
    }

    public void setDe(String de) {
        this.de = de;
    }

    public String getA() {
        return a;
    }

    public void setA(String a) {
        this.a = a;
    }
}
