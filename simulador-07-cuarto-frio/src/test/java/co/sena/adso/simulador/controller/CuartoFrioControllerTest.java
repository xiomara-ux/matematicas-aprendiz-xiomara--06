package co.sena.adso.simulador.controller;

import co.sena.adso.simulador.dto.CuartoFrioResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.StringJoiner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class CuartoFrioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockRestServiceServer mockServer;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockServer.reset();
    }

    @Test
    void simular_ejemploContratoEstadoNormal_retornaPromedioCAlertasCeroYNormal() throws Exception {
        // 1. Llamada a /api/temperatura/promedio
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/promedio"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(MockRestRequestMatchers.jsonPath("$.escalaResultado").value("C"))
                .andExpect(MockRestRequestMatchers.jsonPath("$.lecturas.length()").value(3))
                .andRespond(withSuccess("{\"promedio\": 3.58}", MediaType.APPLICATION_JSON));

        // 2. Llamada a /api/temperatura/convertir para 3 C
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(MockRestRequestMatchers.jsonPath("$.valor").value(3))
                .andExpect(MockRestRequestMatchers.jsonPath("$.de").value("C"))
                .andExpect(MockRestRequestMatchers.jsonPath("$.a").value("C"))
                .andRespond(withSuccess("{\"resultado\": 3.00}", MediaType.APPLICATION_JSON));

        // 3. Llamada a /api/temperatura/convertir para 39 F
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(MockRestRequestMatchers.jsonPath("$.valor").value(39))
                .andExpect(MockRestRequestMatchers.jsonPath("$.de").value("F"))
                .andExpect(MockRestRequestMatchers.jsonPath("$.a").value("C"))
                .andRespond(withSuccess("{\"resultado\": 3.89}", MediaType.APPLICATION_JSON));

        // 4. Llamada a /api/temperatura/convertir para 277 K
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(MockRestRequestMatchers.jsonPath("$.valor").value(277))
                .andExpect(MockRestRequestMatchers.jsonPath("$.de").value("K"))
                .andExpect(MockRestRequestMatchers.jsonPath("$.a").value("C"))
                .andRespond(withSuccess("{\"resultado\": 3.85}", MediaType.APPLICATION_JSON));

        String body = """
                {
                  "lecturas": [
                    {"valor": 3, "escala": "C"},
                    {"valor": 39, "escala": "F"},
                    {"valor": 277, "escala": "K"}
                  ],
                  "maximoC": 4
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.alertas").value(0))
                .andExpect(jsonPath("$.estado").value("NORMAL"))
                .andExpect(jsonPath("$.modoTolerante").doesNotExist())
                .andReturn();

        mockServer.verify();

        CuartoFrioResponse respuesta = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                CuartoFrioResponse.class
        );
        assertEquals(0, respuesta.getPromedioC().compareTo(new BigDecimal("3.58")));
        assertEquals(0L, respuesta.getAlertas());
        assertEquals("NORMAL", respuesta.getEstado());
    }

    @Test
    void simular_lecturasSuperanMaximo_retornaEstadoAlertaYConteoExacto() throws Exception {
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/promedio"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"promedio\": 3.90}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"resultado\": 2.00}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"resultado\": 5.80}", MediaType.APPLICATION_JSON));

        String body = """
                {
                  "lecturas": [
                    {"valor": 2, "escala": "C"},
                    {"valor": 42.44, "escala": "F"}
                  ],
                  "maximoC": 4
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertas").value(1))
                .andExpect(jsonPath("$.estado").value("ALERTA"))
                .andExpect(jsonPath("$.modoTolerante").doesNotExist())
                .andReturn();

        mockServer.verify();

        CuartoFrioResponse respuesta = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                CuartoFrioResponse.class
        );
        assertEquals(0, respuesta.getPromedioC().compareTo(new BigDecimal("3.90")));
    }

    @Test
    void simular_lecturaIgualAlMaximo_noCuentaComoAlerta() throws Exception {
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/promedio"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"promedio\": 4.00}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/convertir"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"resultado\": 4.00}", MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"valor\": 4, \"escala\": \"C\"}], \"maximoC\": 4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertas").value(0))
                .andExpect(jsonPath("$.estado").value("NORMAL"));

        mockServer.verify();
    }

    @Test
    void simular_validacionDatosInvalidos_responde400SinLlamarAlProveedor() throws Exception {
        mockServer.expect(never(), anything());

        // Caso 1: lista de lecturas vacía
        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [], \"maximoC\": 4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty());

        // Caso 2: más de 50 lecturas (51)
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (int i = 0; i < 51; i++) {
            joiner.add("{\"valor\": 2, \"escala\": \"C\"}");
        }
        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": " + joiner + ", \"maximoC\": 4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Caso 3: falta campo obligatorio maximoC
        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"valor\": 3, \"escala\": \"C\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Caso 4: lectura sin valor
        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"escala\": \"C\"}], \"maximoC\": 4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        // Caso 5: tipo incorrecto en maximoC
        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"valor\": 3, \"escala\": \"C\"}], \"maximoC\": \"cuatro\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));

        mockServer.verify();
    }

    @Test
    void simular_rechazoDelProveedor400_responde422ConMensajeDelProveedor() throws Exception {
        String mensajeDelProveedor = "La temperatura está por debajo del cero absoluto (-273.15 C).";

        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/promedio"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"codigo\": \"BAJO_CERO_ABSOLUTO\", \"mensaje\": \"" + mensajeDelProveedor + "\"}"));

        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"valor\": -300, \"escala\": \"C\"}], \"maximoC\": 4}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("DATOS_RECHAZADOS"))
                .andExpect(jsonPath("$.mensaje").value(mensajeDelProveedor))
                .andExpect(jsonPath("$.modoTolerante").doesNotExist());

        mockServer.verify();
    }

    @Test
    void simular_fallaDelProveedor500_responde503ProveedorNoDisponible() throws Exception {
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/promedio"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"valor\": 3, \"escala\": \"C\"}], \"maximoC\": 4}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(jsonPath("$.modoTolerante").doesNotExist());

        mockServer.verify();
    }

    @Test
    void simular_proveedorNoRespondeOTimeout_responde503ProveedorNoDisponible() throws Exception {
        mockServer.expect(requestTo("http://localhost:8080/api/temperatura/promedio"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(request -> {
                    throw new ResourceAccessException("Read timed out");
                });

        mockMvc.perform(post("/api/simulador/cuarto-frio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lecturas\": [{\"valor\": 3, \"escala\": \"C\"}], \"maximoC\": 4}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(jsonPath("$.modoTolerante").doesNotExist());

        mockServer.verify();
    }
}
