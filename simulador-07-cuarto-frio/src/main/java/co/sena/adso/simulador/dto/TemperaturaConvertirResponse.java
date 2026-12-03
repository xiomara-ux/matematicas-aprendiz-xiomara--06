package co.sena.adso.simulador.dto;

import java.math.BigDecimal;

public class TemperaturaConvertirResponse {

    private BigDecimal resultado;

    public TemperaturaConvertirResponse() {
    }

    public TemperaturaConvertirResponse(BigDecimal resultado) {
        this.resultado = resultado;
    }

    public BigDecimal getResultado() {
        return resultado;
    }

    public void setResultado(BigDecimal resultado) {
        this.resultado = resultado;
    }
}
