package hei.school.web;

import java.sql.Timestamp;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.SubmissionRepository;
import hei.school.domain.GradePolicy;
import hei.school.domain.SubmissionContext;

@RestController
public class GradeExportController {

    private final SubmissionRepository submissions;
    private final GradePolicy policy;

    public GradeExportController(SubmissionRepository submissions, GradePolicy policy) {
        this.submissions = submissions;
        this.policy = policy;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        StringBuilder csv = new StringBuilder(
                "reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        submissions.findAll().forEach(context -> csv.append(row(context)).append('\n'));
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(csv.toString());
    }

    private String row(SubmissionContext context) {
        var submission = context.submission();
        var exercise = context.exercise();
        var student = context.student();
        String grade = !submission.graded() ? "" : policy
                .gradeOutOf20(submission.rawPoints(), exercise, submission.submittedAt())
                .toPlainString().replace('.', ',');
        return String.join(";",
                student.reference(),
                student.fullName(),
                student.email(),
                String.valueOf(student.cohort()),
                exercise.title(),
                exercise.deadline() == null ? "" : exercise.deadline().toString(),
                Timestamp.valueOf(submission.submittedAt()).toString(),
                exercise.lateAt(submission.submittedAt()) ? "oui" : "non",
                grade);
    }
}
