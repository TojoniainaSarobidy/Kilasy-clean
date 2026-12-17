package hei.school.application;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import hei.school.application.BusinessException.Reason;
import hei.school.domain.Exercise;
import hei.school.domain.Submission;
import hei.school.domain.SubmissionContext;

@Service
public class SubmissionService {

    public record Receipt(long id, LocalDateTime submittedAt, boolean late) {
    }

    private final ExerciseService exercises;
    private final StudentService students;
    private final TimerService timers;
    private final SubmissionRepository submissions;
    private final Clock clock;

    public SubmissionService(ExerciseService exercises, StudentService students, TimerService timers,
                             SubmissionRepository submissions, Clock clock) {
        this.exercises = exercises;
        this.students = students;
        this.timers = timers;
        this.submissions = submissions;
        this.clock = clock;
    }

    public Receipt submit(long exerciseId, long studentId, String content, String repoUrl) {
        checkDeliverable(content, repoUrl);
        Exercise exercise = exercises.get(exerciseId);
        students.get(studentId);
        if (submissions.exists(exerciseId, studentId)) {
            throw new BusinessException(Reason.CONFLICT, "Cet étudiant a déjà soumis cet exercice");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        timers.checkStillOpen(exercise, studentId, now);
        Submission saved = submissions.save(
                new Submission(null, exerciseId, studentId, content, repoUrl, now, null, null));
        return new Receipt(saved.id(), now, exercise.lateAt(now));
    }

    public SubmissionContext get(long id) {
        return submissions.findById(id)
                .orElseThrow(() -> new BusinessException(Reason.NOT_FOUND, "Soumission introuvable"));
    }

    private void checkDeliverable(String content, String repoUrl) {
        boolean noContent = content == null || content.isBlank();
        boolean noRepo = repoUrl == null || repoUrl.isBlank();
        if (noContent && noRepo) {
            throw new BusinessException(Reason.INVALID, "Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (!noRepo && !repoUrl.startsWith("https://github.com/")) {
            throw new BusinessException(Reason.INVALID, "Le lien doit pointer vers GitHub");
        }
    }
}
