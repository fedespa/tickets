package com.ticket.app.infraestructure.ticketing;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.ticket.app.modules.ticket.api.dto.TicketWithQr;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class TicketPdfService {

    public byte[] generatePdf(List<TicketWithQr> tickets) throws Exception {

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        for (TicketWithQr ticket : tickets) {

            document.add(new Paragraph("Evento: " + ticket.eventName()));
            document.add(new Paragraph("Entrada: " + ticket.ticketName()));

            ImageData imageData = ImageDataFactory.create(ticket.qrBytes());
            Image image = new Image(imageData);
            image.setWidth(150);

            document.add(image);
            document.add(new Paragraph(" "));
        }

        document.close();
        return out.toByteArray();

    }

}
