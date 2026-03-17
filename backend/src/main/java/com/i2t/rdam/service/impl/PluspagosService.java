package com.i2t.rdam.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Servicio de integración con PlusPagos Mock.
 *
 * Encripta datos con AES-256-CBC igual que el crypto.js del mock:
 * - Clave: SHA-256 del secretKey (32 bytes)
 * - IV: 16 bytes aleatorios
 * - Salida: Base64(IV_16_bytes + Ciphertext)
 *
 * Para iniciar un pago, hacer POST al mock con los campos encriptados.
 */
@Slf4j
@Service
public class PluspagosService {

    @Value("${payment.pluspagos.merchant-guid:test-merchant-001}")
    private String merchantGuid;

    @Value("${payment.pluspagos.secret-key:clave-secreta-campus-2026}")
    private String secretKey;

    @Value("${payment.pluspagos.url:http://localhost:3000}")
    private String pasarelaUrl;

    @Value("${payment.gateway.callback-url:http://localhost:8080/api/webhooks/pago-confirmado}")
    private String callbackUrl;

    @Value("${app.url.frontend:http://localhost:5173}")
    private String frontendUrl;

    /**
     * Genera la URL + parámetros para redirigir al usuario a la pasarela.
     * Retorna un form action URL con los campos como query params (o se puede POST
     * via formulario).
     *
     * @param solicitudId   ID de la solicitud
     * @param transaccionId ID único de la transacción (ej: "TXN-42-1234567890")
     * @param montoPesos    monto en pesos (BigDecimal)
     * @return URL completa con parámetros para el redirect
     */
    public String generarUrlPago(Long solicitudId, String transaccionId, java.math.BigDecimal montoPesos) {
        try {
            // El mock espera el monto en centavos como String
            long centavos = montoPesos.multiply(new java.math.BigDecimal("100")).longValue();
            String montoStr = String.valueOf(centavos);

            String urlSuccess = frontendUrl + "/solicitud/" + solicitudId + "/pago-exitoso";
            String urlError = frontendUrl + "/solicitud/" + solicitudId + "/pago-error";

            String montoEnc = encrypt(montoStr);
            String urlSuccessEnc = encrypt(urlSuccess);
            String urlErrorEnc = encrypt(urlError);
            String callbackSuccessEnc = encrypt(callbackUrl);
            String callbackCancelEnc = encrypt(callbackUrl);

            // Construimos la URL del form (el frontend hace un POST a esta URL)
            String params = "Comercio=" + encode(merchantGuid)
                    + "&TransaccionComercioId=" + encode(transaccionId)
                    + "&Monto=" + encode(montoEnc)
                    + "&UrlSuccess=" + encode(urlSuccessEnc)
                    + "&UrlError=" + encode(urlErrorEnc)
                    + "&CallbackSuccess=" + encode(callbackSuccessEnc)
                    + "&CallbackCancel=" + encode(callbackCancelEnc);

            return pasarelaUrl + "?" + params;

        } catch (Exception e) {
            log.error("Error generando URL de pago", e);
            throw new RuntimeException("Error al generar la URL de pago", e);
        }
    }

    /**
     * Encripta un texto con AES-256-CBC.
     * Formato de salida: Base64(IV_16bytes + Ciphertext) — compatible con crypto.js
     * del mock.
     */
    public String encrypt(String plainText) throws Exception {
        // SHA-256 del secretKey → 32 bytes (igual que CryptoJS.SHA256())
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(secretKey.getBytes(StandardCharsets.UTF_8));

        // IV aleatorio de 16 bytes
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);

        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
        byte[] ciphertext = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Combinar IV + ciphertext
        byte[] combined = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    private String encode(String value) {
        return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
