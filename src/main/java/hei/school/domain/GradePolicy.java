package hei.school.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

@Component
public class GradePolicy {

    private static final int MAX_PENALIZED_DAYS = 5;

    public BigDecimal gradeOutOf20(double rawPoints, Exercise exercise, LocalDateTime submittedAt) {
        long penalizedDays = Math.min(exercise.daysLate(submittedAt), MAX_PENALIZED_DAYS);
        BigDecimal weighted = BigDecimal.valueOf(rawPoints)
                .multiply(BigDecimal.valueOf(20))
                .multiply(BigDecimal.valueOf(10 - penalizedDays));
        BigDecimal scale = BigDecimal.valueOf(exercise.maxPoints()).multiply(BigDecimal.TEN);
        return weighted.divide(scale, 1, RoundingMode.HALF_UP);
    }
}
