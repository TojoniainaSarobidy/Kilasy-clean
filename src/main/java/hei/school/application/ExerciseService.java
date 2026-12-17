package hei.school.application;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import hei.school.application.BusinessException.Reason;
import hei.school.domain.Exercise;

@Service
public class ExerciseService {

    private final ExerciseRepository exercises;
    private final Clock clock;

    public ExerciseService(ExerciseRepository exercises, Clock clock) {
        this.exercises = exercises;
        this.clock = clock;
    }

    public List<Exercise> list() {
        return exercises.findAll();
    }

    public Exercise get(long id) {
        return exercises.findById(id)
                .orElseThrow(() -> new BusinessException(Reason.NOT_FOUND, "Exercice introuvable"));
    }

    public Exercise create(Exercise draft) {
        if (draft.title() == null || draft.title().trim().isEmpty()) {
            throw invalid("Le titre est obligatoire");
        }
        if (draft.deadline() == null && !draft.timed()) {
            throw invalid("Il faut une échéance (format AAAA-MM-JJ), une durée en minutes, ou les deux");
        }
        if (draft.overdueOn(LocalDate.now(clock))) {
            throw invalid("L'échéance doit être dans le futur");
        }
        if (draft.timed() && draft.durationMinutes() <= 0) {
            throw invalid("La durée doit être positive");
        }
        if (draft.maxPoints() <= 0) {
            throw invalid("Le barème doit être positif");
        }
        return exercises.save(draft);
    }

    private BusinessException invalid(String message) {
        return new BusinessException(Reason.INVALID, message);
    }
}
