package co.sena.adso.longitud.dto;

import java.util.List;

public class SumarRequest {

    private List<MedidaRequest> medidas;
    private String unidadResultado;

    public SumarRequest() {
    }

    public SumarRequest(List<MedidaRequest> medidas, String unidadResultado) {
        this.medidas = medidas;
        this.unidadResultado = unidadResultado;
    }

    public List<MedidaRequest> getMedidas() {
        return medidas;
    }

    public void setMedidas(List<MedidaRequest> medidas) {
        this.medidas = medidas;
    }

    public String getUnidadResultado() {
        return unidadResultado;
    }

    public void setUnidadResultado(String unidadResultado) {
        this.unidadResultado = unidadResultado;
    }
}
