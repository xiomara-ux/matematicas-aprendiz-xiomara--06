package co.sena.adso.simulador.service;

import co.sena.adso.simulador.client.TemperaturaClient;
import co.sena.adso.simulador.dto.CuartoFrioRequest;
import co.sena.adso.simulador.dto.CuartoFrioResponse;
import co.sena.adso.simulador.dto.LecturaRequest;
import co.sena.adso.simulador.dto.TemperaturaConvertirRequest;
import co.sena.adso.simulador.dto.TemperaturaPromedioRequest;
import co.sena.adso.simulador.exception.SimuladorException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CuartoFrioService {

    private static final int MIN_LECTURAS = 1;
    private static final int MAX_LECTURAS = 50;
    private static final String ESCALA_CELSIUS = "C";

    private final TemperaturaClient temperaturaClient;

    public CuartoFrioService(TemperaturaClient temperaturaClient) {
        this.temperaturaClient = temperaturaClient;
    }

    public CuartoFrioResponse monitorear(CuartoFrioRequest request) {
        validarSolicitud(request);

        List<LecturaRequest> lecturas = request.getLecturas();
        BigDecimal maximoC = request.getMaximoC();

        BigDecimal promedioC = temperaturaClient.calcularPromedio(
                new TemperaturaPromedioRequest(lecturas, ESCALA_CELSIUS)
        );

        long alertas = 0;
        for (LecturaRequest lectura : lecturas) {
            BigDecimal temperaturaEnC = temperaturaClient.convertirTemperatura(
                    new TemperaturaConvertirRequest(lectura.getValor(), lectura.getEscala(), ESCALA_CELSIUS)
            );
            if (temperaturaEnC.compareTo(maximoC) > 0) {
                alertas++;
            }
        }

        String estado = (alertas > 0 || promedioC.compareTo(maximoC) > 0) ? "ALERTA" : "NORMAL";
        return new CuartoFrioResponse(promedioC, alertas, estado);
    }

    private void validarSolicitud(CuartoFrioRequest request) {
        if (request == null || request.getLecturas() == null || request.getMaximoC() == null) {
            throw new SimuladorException(
                    HttpStatus.BAD_REQUEST,
                    "SOLICITUD_INVALIDA",
                    "Los campos 'lecturas' y 'maximoC' son obligatorios."
            );
        }

        List<LecturaRequest> lecturas = request.getLecturas();
        if (lecturas.size() < MIN_LECTURAS || lecturas.size() > MAX_LECTURAS) {
            throw new SimuladorException(
                    HttpStatus.BAD_REQUEST,
                    "SOLICITUD_INVALIDA",
                    "La lista de lecturas debe tener entre 1 y 50 elementos."
            );
        }

        for (LecturaRequest lectura : lecturas) {
            if (lectura == null || lectura.getValor() == null || lectura.getEscala() == null) {
                throw new SimuladorException(
                        HttpStatus.BAD_REQUEST,
                        "SOLICITUD_INVALIDA",
                        "Cada lectura debe contener 'valor' y 'escala'."
                );
            }
        }
    }
}
