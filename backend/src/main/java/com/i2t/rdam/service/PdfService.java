package com.i2t.rdam.service;

import com.i2t.rdam.model.Solicitud;

public interface PdfService {
    /**
     * Genera un certificado en formato PDF usando los datos de la solicitud.
     * 
     * @param solicitud La solicitud aprobada y pagada.
     * @return El PDF generado en formato byte array.
     */
    byte[] generarCertificado(Solicitud solicitud);
}
