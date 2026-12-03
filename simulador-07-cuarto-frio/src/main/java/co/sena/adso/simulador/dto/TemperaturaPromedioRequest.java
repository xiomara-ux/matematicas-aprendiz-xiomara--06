package co.sena.adso.simulador.dto;

import java.util.List;

public class TemperaturaPromedioRequest {

    private List<LecturaRequest> lecturas;
    private String escalaResultado;

    public TemperaturaPromedioRequest() {
    }

    public TemperaturaPromedioRequest(List<LecturaRequest> lecturas, String escalaResultado) {
        this.lecturas = lecturas;
        this.escalaResultado = escalaResultado;
    }

    public List<LecturaRequest> getLecturas() {
        return lecturas;
    }

    public void setLecturas(List<LecturaRequest> lecturas) {
        this.lecturas = lecturas;
    }

    public String getEscalaResultado() {
        return escalaResultado;
    }

    public void setEscalaResultado(String escalaResultado) {
        this.escalaResultado = escalaResultado;
    }
}
