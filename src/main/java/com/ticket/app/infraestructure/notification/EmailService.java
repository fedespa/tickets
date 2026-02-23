package com.ticket.app.infraestructure.notification;

import com.ticket.app.modules.user.events.UserCreatedEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${external.api.url}")
    private String apiUrl;

    public void sendTickets(String email, byte[] pdf) throws MessagingException, MailException {
        try {
            MimeMessage message = this.mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("Tus boletos");
            helper.setText("Hola, adjuntamos tus boletos en PDF.", false);

            ByteArrayResource resource = new ByteArrayResource(pdf);
            helper.addAttachment("tickets.pdf", resource);

            this.mailSender.send(message);
            System.out.println("Correo enviado a: " + email);

        } catch (MessagingException | MailException e) {
            throw e;
        }
    };

    public void sendVerificationEmail(UserCreatedEvent event) throws MessagingException, MailException {
        MimeMessage message = this.mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(event.email());
        helper.setSubject("Verifica tu correo electrónico");

        String htmlContent = getContent(event);

        helper.setText(htmlContent, true);

        this.mailSender.send(message);
        System.out.println("Correo de verificación enviado a: " + event.email());
    }

    private String getContent(UserCreatedEvent event) {
        String verificationLink = this.apiUrl + "/api/auth/verify?token=" + event.verificationToken();

        String htmlContent = """
            <html>
            <body>
                <p>Hola,</p>
                <p>Gracias por registrarte. Haz clic en el siguiente enlace para verificar tu correo:</p>
                <p><a href="%s">Verificar Email</a></p>
                <br>
                <p>Si no creaste esta cuenta, ignora este correo.</p>
            </body>
            </html>
            """.formatted(verificationLink);
        return htmlContent;
    }

}
