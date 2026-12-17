package hei.school.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Exercise(Long id, Long teacherId, String title, String description,
                       double maxPoints, LocalDate deadline, Integer durationMinutes) {

    public boolean timed() {
        return durationMinutes != null;
    }

    public boolean lateAt(LocalDateTime submittedAt) {
        return deadline != null && submittedAt.toLocalDate().isAfter(deadline);
    }

    public long daysLate(LocalDateTime submittedAt) {
        if (deadline == null) {
            return 0;
        }
        long minutes = Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
        return minutes <= 0 ? 0 : (minutes + 1439) / 1440;
    }

    public boolean overdueOn(LocalDate day) {
        return deadline != null && deadline.isBefore(day);
    }

    public boolean allows(double points) {
        return points >= 0 && points <= maxPoints;
    }
}
