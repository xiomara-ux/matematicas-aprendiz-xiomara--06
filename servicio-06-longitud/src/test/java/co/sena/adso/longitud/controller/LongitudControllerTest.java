package co.sena.adso.longitud.controller;

import co.sena.adso.longitud.dto.ConvertirResponse;
import co.sena.adso.longitud.dto.SumarResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.StringJoiner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LongitudControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void convertir_ejemploContratoPieAMetro_retorna3Punto048ExactoSinCamposExtra() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 10, \"de\": \"PIE\", \"a\": \"M\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.resultado").isNumber())
                .andExpect(jsonPath("$.compatibilidad").doesNotExist())
                .andReturn();

        ConvertirResponse respuesta = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ConvertirResponse.class
        );
        assertEquals(0, respuesta.getResultado().compareTo(new BigDecimal("3.048")));
    }

    @Test
    void convertir_todasLasUnidadesYRedondeoHalfUp_retornaValoresExactos() throws Exception {
        // 1 PULGADA = 2.54 CM
        MvcResult resPulgada = mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 1, \"de\": \"PULGADA\", \"a\": \"CM\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compatibilidad").doesNotExist())
                .andReturn();
        ConvertirResponse r1 = objectMapper.readValue(resPulgada.getResponse().getContentAsString(), ConvertirResponse.class);
        assertEquals(0, r1.getResultado().compareTo(new BigDecimal("2.54")));

        // 1 M a PIE = 1 / 0.3048 = 3.2808398... -> redondeado HALF_UP a 4 decimales: 3.2808
        MvcResult resPie = mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 1, \"de\": \"M\", \"a\": \"PIE\"}"))
                .andExpect(status().isOk())
                .andReturn();
        ConvertirResponse r2 = objectMapper.readValue(resPie.getResponse().getContentAsString(), ConvertirResponse.class);
        assertEquals(0, r2.getResultado().compareTo(new BigDecimal("3.2808")));

        // 1 KM a MM = 1 000 000
        MvcResult resKm = mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 1, \"de\": \"KM\", \"a\": \"MM\"}"))
                .andExpect(status().isOk())
                .andReturn();
        ConvertirResponse r3 = objectMapper.readValue(resKm.getResponse().getContentAsString(), ConvertirResponse.class);
        assertEquals(0, r3.getResultado().compareTo(new BigDecimal("1000000")));
    }

    @Test
    void convertir_casosLimiteCeroYMilMillones_retornaResultadoExacto() throws Exception {
        // Límite mínimo: valor = 0
        MvcResult resCero = mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 0, \"de\": \"KM\", \"a\": \"MM\"}"))
                .andExpect(status().isOk())
                .andReturn();
        ConvertirResponse rCero = objectMapper.readValue(resCero.getResponse().getContentAsString(), ConvertirResponse.class);
        assertEquals(0, rCero.getResultado().compareTo(BigDecimal.ZERO));

        // Límite máximo exacto: valor = 1 000 000 000 (10^9)
        MvcResult resMax = mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 1000000000, \"de\": \"MM\", \"a\": \"KM\"}"))
                .andExpect(status().isOk())
                .andReturn();
        ConvertirResponse rMax = objectMapper.readValue(resMax.getResponse().getContentAsString(), ConvertirResponse.class);
        assertEquals(0, rMax.getResultado().compareTo(new BigDecimal("1000")));
    }

    @Test
    void convertir_unidadDesconocida_retorna400UnidadDesconocida() throws Exception {
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 10, \"de\": \"YARDA\", \"a\": \"M\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("UNIDAD_DESCONOCIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void convertir_valorNegativo_retorna400ValorNegativo() throws Exception {
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": -0.01, \"de\": \"M\", \"a\": \"CM\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALOR_NEGATIVO"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void convertir_valorMayorAMilMillones_retorna400FueraDeRango() throws Exception {
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 1000000000.0001, \"de\": \"M\", \"a\": \"KM\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("FUERA_DE_RANGO"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void convertir_camposFaltantesOTipoIncorrecto_retorna400SolicitudInvalida() throws Exception {
        // Falta campo obligatorio 'a'
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 10, \"de\": \"M\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Tipo incorrecto: texto en vez de número
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": \"diez\", \"de\": \"M\", \"a\": \"CM\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Tipo incorrecto: número en vez de texto para unidad (coerción deshabilitada)
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"valor\": 10, \"de\": 123, \"a\": \"CM\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Cuerpo vacío
        mockMvc.perform(post("/api/longitud/convertir")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void sumar_ejemploContrato_retorna3Punto5048SinCamposExtra() throws Exception {
        String body = """
                {
                  "medidas": [
                    {"valor": 3, "unidad": "M"},
                    {"valor": 20, "unidad": "CM"},
                    {"valor": 1, "unidad": "PIE"}
                  ],
                  "unidadResultado": "M"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.total").isNumber())
                .andExpect(jsonPath("$.compatibilidad").doesNotExist())
                .andReturn();

        SumarResponse respuesta = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                SumarResponse.class
        );
        assertEquals(0, respuesta.getTotal().compareTo(new BigDecimal("3.5048")));
    }

    @Test
    void sumar_precisionCompletaAntesDeRedondear_evitaErrorDeRedondeoIntermedio() throws Exception {
        // 1 M en PIE = 3.280839895... Si se redondeara antes a 3.2808 x 3 = 9.8424 (incorrecto).
        // Con precisión completa: 3 M / 0.3048 = 9.8425196... -> redondeo final HALF_UP = 9.8425
        String body = """
                {
                  "medidas": [
                    {"valor": 1, "unidad": "M"},
                    {"valor": 1, "unidad": "M"},
                    {"valor": 1, "unidad": "M"}
                  ],
                  "unidadResultado": "PIE"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        SumarResponse respuesta = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                SumarResponse.class
        );
        assertEquals(0, respuesta.getTotal().compareTo(new BigDecimal("9.8425")));
    }

    @Test
    void sumar_casoLimite50Medidas_retornaSumaCorrecta() throws Exception {
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (int i = 0; i < 50; i++) {
            joiner.add("{\"valor\": 10, \"unidad\": \"CM\"}");
        }
        String body = "{\"medidas\": " + joiner + ", \"unidadResultado\": \"M\"}";

        MvcResult result = mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        SumarResponse respuesta = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                SumarResponse.class
        );
        assertEquals(0, respuesta.getTotal().compareTo(new BigDecimal("5")));
    }

    @Test
    void sumar_listaVaciaOMasDe50Medidas_retorna400CantidadInvalida() throws Exception {
        // Lista vacía
        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medidas\": [], \"unidadResultado\": \"M\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CANTIDAD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        // 51 medidas (excede el máximo de 50)
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (int i = 0; i < 51; i++) {
            joiner.add("{\"valor\": 1, \"unidad\": \"M\"}");
        }
        String body51 = "{\"medidas\": " + joiner + ", \"unidadResultado\": \"M\"}";

        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body51))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CANTIDAD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void sumar_unidadDesconocida_retorna400UnidadDesconocida() throws Exception {
        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medidas\": [{\"valor\": 2, \"unidad\": \"MILLA\"}], \"unidadResultado\": \"M\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("UNIDAD_DESCONOCIDA"));

        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medidas\": [{\"valor\": 2, \"unidad\": \"M\"}], \"unidadResultado\": \"MILLA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("UNIDAD_DESCONOCIDA"));
    }

    @Test
    void sumar_valorNegativo_retorna400ValorNegativo() throws Exception {
        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medidas\": [{\"valor\": 5, \"unidad\": \"M\"}, {\"valor\": -1, \"unidad\": \"CM\"}], \"unidadResultado\": \"M\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALOR_NEGATIVO"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void sumar_camposFaltantesOTipoIncorrecto_retorna400SolicitudInvalida() throws Exception {
        // Falta unidadResultado
        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medidas\": [{\"valor\": 2, \"unidad\": \"M\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Elemento sin campo valor
        mockMvc.perform(post("/api/longitud/sumar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"medidas\": [{\"unidad\": \"M\"}], \"unidadResultado\": \"M\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
