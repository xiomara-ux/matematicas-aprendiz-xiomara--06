package co.sena.adso.simulador.dto;

import java.math.BigDecimal;

public class TemperaturaPromedioResponse {

    private BigDecimal promedio;

    public TemperaturaPromedioResponse() {
    }

    public TemperaturaPromedioResponse(BigDecimal promedio) {
        this.promedio = promedio;
    }

    public BigDecimal getPromedio() {
        return promedio;
    }

    public void setPromedio(BigDecimal promedio) {
        this.promedio = promedio;
    }
}
