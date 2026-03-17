package com.i2t.rdam.service.impl;

import com.i2t.rdam.model.Solicitud;
import com.i2t.rdam.model.Usuario;
import com.i2t.rdam.service.PdfService;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class PdfServiceImpl implements PdfService {

        @Override
        public byte[] generarCertificado(Solicitud solicitud) {
                log.info("Generando PDF para solicitud: {}", solicitud.getNumeroSolicitud());
                try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                        PdfWriter writer = new PdfWriter(baos);
                        PdfDocument pdf = new PdfDocument(writer);
                        Document document = new Document(pdf);

                        Usuario ciudadano = solicitud.getCiudadano();
                        String titulo = solicitud.getTipoCertificado().getNombre();

                        PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
                        PdfFont normal = PdfFontFactory.createFont(StandardFonts.HELVETICA);

                        // Cabecera institucional
                        document.add(new Paragraph("REPÚBLICA ARGENTINA")
                                        .setFont(bold)
                                        .setTextAlignment(TextAlignment.CENTER)
                                        .setFontSize(16));
                        document.add(new Paragraph("Registro de Deudores Alimentarios Morosos (RDAM)")
                                        .setFont(bold)
                                        .setTextAlignment(TextAlignment.CENTER)
                                        .setFontSize(12)
                                        .setFontColor(ColorConstants.GRAY)
                                        .setMarginBottom(30));

                        // Título del Certificado
                        document.add(new Paragraph("CERTIFICADO DE REGISTRO DE DEUDORES ALIMENTARIOS MOROSOS")
                                        .setFont(bold)
                                        .setTextAlignment(TextAlignment.CENTER)
                                        .setFontSize(16)
                                        .setMarginBottom(30));

                        // Cuerpo del certificado
                        Paragraph body = new Paragraph()
                                        .setFont(normal)
                                        .setFontSize(12)
                                        .setTextAlignment(TextAlignment.JUSTIFIED)
                                        .setMarginBottom(40);

                        body.add("Se certifica por medio del presente documento que el ciudadano/a ");
                        body.add(new Text(ciudadano.getNombre() + " " + ciudadano.getApellido()).setFont(bold));
                        body.add(", titular del CUIL N° ");
                        body.add(new Text(ciudadano.getCuil()).setFont(bold));
                        body.add(
                                        ", acorde en un todo a la revisión de nuestros sistemas, NO SE ENCUENTRA REGISTRADO/A como deudor/a alimentario/a moroso/a al día de la fecha de emisión del presente certificado.");

                        document.add(body);

                        // Información técnica de seguridad y fechas
                        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                        LocalDateTime fecha = solicitud.getFechaEmision() != null ? solicitud.getFechaEmision()
                                        : LocalDateTime.now();

                        document.add(new Paragraph("Información de Emisión:")
                                        .setFont(bold)
                                        .setFontSize(10)
                                        .setMarginTop(20));
                        document.add(new Paragraph("Fecha y hora: " + fecha.format(dtf))
                                        .setFont(normal)
                                        .setFontSize(10));
                        document.add(new Paragraph("N° de Solicitud: " + solicitud.getNumeroSolicitud())
                                        .setFont(normal)
                                        .setFontSize(10));
                        document.add(new Paragraph("Transacción de Pago: "
                                        + (solicitud.getIdTransaccion() != null ? solicitud.getIdTransaccion() : "N/A"))
                                        .setFont(normal)
                                        .setFontSize(10));

                        // Firma (simulada)
                        document.add(new Paragraph(
                                        "\n\n\n___________________________________\nFirma Electrónica Autorizada\nMinisterio de Justicia y Derechos Humanos")
                                        .setFont(normal)
                                        .setTextAlignment(TextAlignment.RIGHT)
                                        .setFontSize(10)
                                        .setMarginTop(50));

                        document.close();
                        log.info("PDF generado exitosamente ({} bytes)", baos.size());
                        return baos.toByteArray();

                } catch (Exception e) {
                        log.error("Error al generar el certificado PDF", e);
                        throw new RuntimeException("No se pudo generar el documento PDF", e);
                }
        }
}
