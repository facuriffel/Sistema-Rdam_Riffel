package com.i2t.rdam.controller;

import com.i2t.rdam.service.PagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhooks", description = "Callbacks de pasarela de pago")
public class WebhookController {

    private final PagoService pagoService;

    /**
     * Endpoint que la PASARELA llama cuando un pago es procesado.
     *
     * El mock PlusPagos envía el callback SIN header X-Signature,
     * por eso se declara como required = false.
     * En producción con una pasarela real, validar la firma HMAC SHA-256 aquí.
     */
    @PostMapping("/pago-confirmado")
    @Operation(summary = "Callback de pago confirmado desde la pasarela")
    public ResponseEntity<Void> pagoConfirmado(
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestBody Map<String, Object> payload) {

        log.info("Webhook/callback pago recibido: {}", payload);
        pagoService.procesarCallbackPasarela(payload, signature);
        return ResponseEntity.ok().build();
    }
}
