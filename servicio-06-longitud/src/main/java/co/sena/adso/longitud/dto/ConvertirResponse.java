package co.sena.adso.longitud.dto;

import java.math.BigDecimal;

public class ConvertirResponse {

    private BigDecimal resultado;

    public ConvertirResponse() {
    }

    public ConvertirResponse(BigDecimal resultado) {
        this.resultado = resultado;
    }

    public BigDecimal getResultado() {
        return resultado;
    }

    public void setResultado(BigDecimal resultado) {
        this.resultado = resultado;
    }
}
