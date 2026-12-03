package co.sena.adso.simulador.controller;

import co.sena.adso.simulador.dto.CuartoFrioRequest;
import co.sena.adso.simulador.dto.CuartoFrioResponse;
import co.sena.adso.simulador.service.CuartoFrioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulador")
public class CuartoFrioController {

    private final CuartoFrioService cuartoFrioService;

    public CuartoFrioController(CuartoFrioService cuartoFrioService) {
        this.cuartoFrioService = cuartoFrioService;
    }

    @PostMapping("/cuarto-frio")
    public ResponseEntity<CuartoFrioResponse> simular(@RequestBody(required = false) CuartoFrioRequest request) {
        return ResponseEntity.ok(cuartoFrioService.monitorear(request));
    }
}
