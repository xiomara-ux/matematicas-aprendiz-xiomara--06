package co.sena.adso.longitud.controller;

import co.sena.adso.longitud.dto.ConvertirRequest;
import co.sena.adso.longitud.dto.ConvertirResponse;
import co.sena.adso.longitud.dto.SumarRequest;
import co.sena.adso.longitud.dto.SumarResponse;
import co.sena.adso.longitud.service.LongitudService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/longitud")
public class LongitudController {

    private final LongitudService longitudService;

    public LongitudController(LongitudService longitudService) {
        this.longitudService = longitudService;
    }

    @PostMapping("/convertir")
    public ResponseEntity<ConvertirResponse> convertir(@RequestBody(required = false) ConvertirRequest request) {
        return ResponseEntity.ok(longitudService.convertir(request));
    }

    @PostMapping("/sumar")
    public ResponseEntity<SumarResponse> sumar(@RequestBody(required = false) SumarRequest request) {
        return ResponseEntity.ok(longitudService.sumar(request));
    }
}
