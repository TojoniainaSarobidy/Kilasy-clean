package hei.school.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import hei.school.application.GradeNotification;
import hei.school.application.GradeNotifier;

@Component
@Order(2)
public class SmsGradeNotifier implements GradeNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(SmsGradeNotifier.class);

    @Override
    public void send(GradeNotification n) {
        LOG.info("[SMS] {} : Votre note pour « {} » est disponible : {}/20.",
                n.student().phone(), n.exerciseTitle(), n.grade().toPlainString().replace('.', ','));
    }
}
