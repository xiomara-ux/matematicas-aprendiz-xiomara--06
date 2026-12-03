package co.sena.adso.longitud.dto;

import java.math.BigDecimal;

public class ConvertirRequest {

    private BigDecimal valor;
    private String de;
    private String a;

    public ConvertirRequest() {
    }

    public ConvertirRequest(BigDecimal valor, String de, String a) {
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
