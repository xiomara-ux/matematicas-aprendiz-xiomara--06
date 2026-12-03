package co.sena.adso.simulador.dto;

import java.math.BigDecimal;
import java.util.List;

public class CuartoFrioRequest {

    private List<LecturaRequest> lecturas;
    private BigDecimal maximoC;

    public CuartoFrioRequest() {
    }

    public CuartoFrioRequest(List<LecturaRequest> lecturas, BigDecimal maximoC) {
        this.lecturas = lecturas;
        this.maximoC = maximoC;
    }

    public List<LecturaRequest> getLecturas() {
        return lecturas;
    }

    public void setLecturas(List<LecturaRequest> lecturas) {
        this.lecturas = lecturas;
    }

    public BigDecimal getMaximoC() {
        return maximoC;
    }

    public void setMaximoC(BigDecimal maximoC) {
        this.maximoC = maximoC;
    }
}
