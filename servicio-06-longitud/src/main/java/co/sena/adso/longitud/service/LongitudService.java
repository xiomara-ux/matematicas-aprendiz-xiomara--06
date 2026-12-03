package co.sena.adso.longitud.service;

import co.sena.adso.longitud.dto.ConvertirRequest;
import co.sena.adso.longitud.dto.ConvertirResponse;
import co.sena.adso.longitud.dto.MedidaRequest;
import co.sena.adso.longitud.dto.SumarRequest;
import co.sena.adso.longitud.dto.SumarResponse;
import co.sena.adso.longitud.exception.ApiException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class LongitudService {

    private static final BigDecimal MAX_VALOR_CONVERTIR = new BigDecimal("1000000000");
    private static final int MIN_MEDIDAS = 1;
    private static final int MAX_MEDIDAS = 50;
    private static final int ESCALA_RESULTADO = 4;

    private static final Map<String, BigDecimal> FACTORES_A_METROS = Map.of(
            "MM", new BigDecimal("0.001"),
            "CM", new BigDecimal("0.01"),
            "M", BigDecimal.ONE,
            "KM", new BigDecimal("1000"),
            "PULGADA", new BigDecimal("0.0254"),
            "PIE", new BigDecimal("0.3048")
    );

    public ConvertirResponse convertir(ConvertirRequest request) {
        if (request == null || request.getValor() == null || request.getDe() == null || request.getA() == null) {
            throw new ApiException(
                    "SOLICITUD_INVALIDA",
                    "Los campos 'valor', 'de' y 'a' son obligatorios."
            );
        }

        BigDecimal factorOrigen = obtenerFactor(request.getDe());
        BigDecimal factorDestino = obtenerFactor(request.getA());
        BigDecimal valor = request.getValor();

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(
                    "VALOR_NEGATIVO",
                    "El valor de la longitud no puede ser negativo."
            );
        }

        if (valor.compareTo(MAX_VALOR_CONVERTIR) > 0) {
            throw new ApiException(
                    "FUERA_DE_RANGO",
                    "El valor supera el máximo permitido de 1 000 000 000."
            );
        }

        BigDecimal valorEnMetros = valor.multiply(factorOrigen);
        BigDecimal resultado = valorEnMetros.divide(factorDestino, ESCALA_RESULTADO, RoundingMode.HALF_UP);
        return new ConvertirResponse(resultado);
    }

    public SumarResponse sumar(SumarRequest request) {
        if (request == null || request.getMedidas() == null || request.getUnidadResultado() == null) {
            throw new ApiException(
                    "SOLICITUD_INVALIDA",
                    "Los campos 'medidas' y 'unidadResultado' son obligatorios."
            );
        }

        List<MedidaRequest> medidas = request.getMedidas();
        if (medidas.size() < MIN_MEDIDAS || medidas.size() > MAX_MEDIDAS) {
            throw new ApiException(
                    "CANTIDAD_INVALIDA",
                    "La lista debe contener entre 1 y 50 medidas."
            );
        }

        BigDecimal factorDestino = obtenerFactor(request.getUnidadResultado());
        BigDecimal totalEnMetros = BigDecimal.ZERO;

        for (MedidaRequest medida : medidas) {
            if (medida == null || medida.getValor() == null || medida.getUnidad() == null) {
                throw new ApiException(
                        "SOLICITUD_INVALIDA",
                        "Cada medida debe incluir 'valor' y 'unidad'."
                );
            }

            BigDecimal factorMedida = obtenerFactor(medida.getUnidad());

            if (medida.getValor().compareTo(BigDecimal.ZERO) < 0) {
                throw new ApiException(
                        "VALOR_NEGATIVO",
                        "Ningún valor de longitud puede ser negativo."
                );
            }

            totalEnMetros = totalEnMetros.add(medida.getValor().multiply(factorMedida));
        }

        BigDecimal total = totalEnMetros.divide(factorDestino, ESCALA_RESULTADO, RoundingMode.HALF_UP);
        return new SumarResponse(total);
    }

    private BigDecimal obtenerFactor(String unidad) {
        BigDecimal factor = FACTORES_A_METROS.get(unidad);
        if (factor == null) {
            throw new ApiException(
                    "UNIDAD_DESCONOCIDA",
                    "La unidad '" + unidad + "' no es válida. Unidades permitidas: MM, CM, M, KM, PULGADA y PIE."
            );
        }
        return factor;
    }
}
