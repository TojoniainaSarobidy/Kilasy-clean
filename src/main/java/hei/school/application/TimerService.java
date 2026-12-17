package hei.school.application;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import hei.school.application.BusinessException.Reason;
import hei.school.domain.Exercise;

@Service
public class TimerService {

    public record Timer(LocalDateTime startedAt, int durationMinutes, boolean created) {

        public LocalDateTime endsAt() {
            return startedAt.plusMinutes(durationMinutes);
        }
    }

    private final ExerciseService exercises;
    private final StudentService students;
    private final ExerciseStartRepository starts;
    private final Clock clock;

    public TimerService(ExerciseService exercises, StudentService students,
                        ExerciseStartRepository starts, Clock clock) {
        this.exercises = exercises;
        this.students = students;
        this.starts = starts;
        this.clock = clock;
    }

    public Timer start(long exerciseId, long studentId) {
        Exercise exercise = exercises.get(exerciseId);
        if (!exercise.timed()) {
            throw new BusinessException(Reason.INVALID, "Cet exercice n'est pas minuté");
        }
        students.get(studentId);
        return starts.find(exerciseId, studentId)
                .map(startedAt -> new Timer(startedAt, exercise.durationMinutes(), false))
                .orElseGet(() -> {
                    LocalDateTime now = LocalDateTime.now(clock);
                    starts.save(exerciseId, studentId, now);
                    return new Timer(now, exercise.durationMinutes(), true);
                });
    }

    public void checkStillOpen(Exercise exercise, long studentId, LocalDateTime now) {
        if (!exercise.timed()) {
            return;
        }
        LocalDateTime startedAt = starts.find(exercise.id(), studentId)
                .orElseThrow(() -> new BusinessException(Reason.REFUSED,
                        "Cet exercice est minuté : démarrez-le avec POST /exercises/" + exercise.id()
                                + "/start avant de soumettre"));
        if (now.isAfter(startedAt.plusMinutes(exercise.durationMinutes()))) {
            throw new BusinessException(Reason.REFUSED, "Temps écoulé : l'exercice durait "
                    + exercise.durationMinutes() + " minutes et a été démarré à " + startedAt);
        }
    }
}
