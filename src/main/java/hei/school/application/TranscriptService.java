package hei.school.application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import hei.school.domain.Exercise;
import hei.school.domain.GradePolicy;
import hei.school.domain.Student;
import hei.school.domain.Submission;

@Service
public class TranscriptService {

    public enum Status { NOT_SUBMITTED, TO_SUBMIT, PENDING, GRADED }

    public record Line(Exercise exercise, Submission submission, Status status,
                       BigDecimal grade, Long timeUsedMinutes) {
    }

    public record Transcript(Student student, List<Line> lines, BigDecimal average) {
    }

    private final StudentService students;
    private final ExerciseRepository exercises;
    private final SubmissionRepository submissions;
    private final ExerciseStartRepository starts;
    private final GradePolicy policy;
    private final Clock clock;

    public TranscriptService(StudentService students, ExerciseRepository exercises,
                             SubmissionRepository submissions, ExerciseStartRepository starts,
                             GradePolicy policy, Clock clock) {
        this.students = students;
        this.exercises = exercises;
        this.submissions = submissions;
        this.starts = starts;
        this.policy = policy;
        this.clock = clock;
    }

    public Transcript build(long studentId) {
        Student student = students.get(studentId);
        Map<Long, Submission> submitted = submissions.findByStudent(studentId).stream()
                .collect(Collectors.toMap(Submission::exerciseId, Function.identity()));
        Map<Long, LocalDateTime> started = starts.findByStudent(studentId);
        List<Line> lines = exercises.findAll().stream()
                .map(exercise -> line(exercise, submitted.get(exercise.id()), started.get(exercise.id())))
                .toList();
        return new Transcript(student, lines, average(lines));
    }

    private Line line(Exercise exercise, Submission submission, LocalDateTime startedAt) {
        if (submission == null) {
            Status status = exercise.overdueOn(LocalDate.now(clock)) ? Status.NOT_SUBMITTED : Status.TO_SUBMIT;
            return new Line(exercise, null, status, null, null);
        }
        Long timeUsed = exercise.timed() && startedAt != null
                ? Duration.between(startedAt, submission.submittedAt()).toMinutes()
                : null;
        if (!submission.graded()) {
            return new Line(exercise, submission, Status.PENDING, null, timeUsed);
        }
        BigDecimal grade = policy.gradeOutOf20(submission.rawPoints(), exercise, submission.submittedAt());
        return new Line(exercise, submission, Status.GRADED, grade, timeUsed);
    }

    private BigDecimal average(List<Line> lines) {
        List<BigDecimal> grades = lines.stream().map(Line::grade).filter(Objects::nonNull).toList();
        if (grades.isEmpty()) {
            return null;
        }
        BigDecimal total = grades.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.divide(BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
    }
}
