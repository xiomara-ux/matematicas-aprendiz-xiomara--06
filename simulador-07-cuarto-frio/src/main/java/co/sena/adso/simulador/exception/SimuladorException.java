package co.sena.adso.simulador.exception;

import org.springframework.http.HttpStatus;

public class SimuladorException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public SimuladorException(HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }
}
