package co.sena.adso.simulador.client;

import co.sena.adso.simulador.dto.ErrorResponse;
import co.sena.adso.simulador.dto.TemperaturaConvertirRequest;
import co.sena.adso.simulador.dto.TemperaturaConvertirResponse;
import co.sena.adso.simulador.dto.TemperaturaPromedioRequest;
import co.sena.adso.simulador.dto.TemperaturaPromedioResponse;
import co.sena.adso.simulador.exception.SimuladorException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

@Component
public class TemperaturaClient {

    private final RestClient restClient;

    public TemperaturaClient(
            RestClient.Builder restClientBuilder,
            @Value("${proveedor.url}") String proveedorUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(proveedorUrl)
                .build();
    }

    public BigDecimal calcularPromedio(TemperaturaPromedioRequest request) {
        TemperaturaPromedioResponse response = ejecutarLlamada(
                "/api/temperatura/promedio",
                request,
                TemperaturaPromedioResponse.class
        );
        if (response == null || response.getPromedio() == null) {
            throw new SimuladorException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PROVEEDOR_NO_DISPONIBLE",
                    "El servicio de matemáticas no respondió."
            );
        }
        return response.getPromedio();
    }

    public BigDecimal convertirTemperatura(TemperaturaConvertirRequest request) {
        TemperaturaConvertirResponse response = ejecutarLlamada(
                "/api/temperatura/convertir",
                request,
                TemperaturaConvertirResponse.class
        );
        if (response == null || response.getResultado() == null) {
            throw new SimuladorException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PROVEEDOR_NO_DISPONIBLE",
                    "El servicio de matemáticas no respondió."
            );
        }
        return response.getResultado();
    }

    private <T> T ejecutarLlamada(String ruta, Object payload, Class<T> responseType) {
        try {
            return restClient.post()
                    .uri(ruta)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(responseType);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
                String mensajeProveedor = "El proveedor rechazó los datos.";
                try {
                    ErrorResponse errorProveedor = ex.getResponseBodyAs(ErrorResponse.class);
                    if (errorProveedor != null
                            && errorProveedor.getMensaje() != null
                            && !errorProveedor.getMensaje().isBlank()) {
                        mensajeProveedor = errorProveedor.getMensaje();
                    }
                } catch (Exception ignored) {
                }
                throw new SimuladorException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "DATOS_RECHAZADOS",
                        mensajeProveedor
                );
            }
            throw new SimuladorException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PROVEEDOR_NO_DISPONIBLE",
                    "El servicio de matemáticas no respondió."
            );
        } catch (RestClientException ex) {
            throw new SimuladorException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "PROVEEDOR_NO_DISPONIBLE",
                    "El servicio de matemáticas no respondió."
            );
        }
    }
}
