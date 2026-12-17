package hei.school.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import hei.school.application.GradeNotification;
import hei.school.application.GradeNotifier;

@Component
@Order(1)
public class EmailGradeNotifier implements GradeNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(EmailGradeNotifier.class);

    private final JavaMailSender mailSender;

    public EmailGradeNotifier(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void send(GradeNotification n) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(n.student().email());
        message.setSubject("Kilasy : nouvelle note pour " + n.exerciseTitle());
        message.setText(body(n));
        mailSender.send(message);
        LOG.info("Email de note envoyé à {}", n.student().email());
    }

    private String body(GradeNotification n) {
        String text = "Bonjour " + n.student().firstName() + ",\n\n"
                + "Ta note pour « " + n.exerciseTitle() + " » est disponible : " + n.grade() + "/20.\n";
        if (n.feedback() != null && !n.feedback().isBlank()) {
            text += "\nCommentaire de l'enseignant : " + n.feedback() + "\n";
        }
        return text + "\nL'équipe Kilasy";
    }
}
