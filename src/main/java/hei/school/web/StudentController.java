package hei.school.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.StudentService;
import hei.school.application.TranscriptService;
import hei.school.domain.Student;

@RestController
public class StudentController {

    private final StudentService students;
    private final TranscriptService transcripts;

    public StudentController(StudentService students, TranscriptService transcripts) {
        this.students = students;
        this.transcripts = transcripts;
    }

    @GetMapping("/students")
    public List<Map<String, Object>> list() {
        return students.list().stream().map(this::toJson).toList();
    }

    @GetMapping("/students/{id}/transcript")
    public Map<String, Object> transcript(@PathVariable long id) {
        TranscriptService.Transcript transcript = transcripts.build(id);
        Student student = transcript.student();
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.reference());
        report.put("student", student.fullName());
        report.put("email", student.email());
        report.put("cohort", student.cohort());
        report.put("exercises", transcript.lines().stream().map(this::toJson).toList());
        report.put("average", transcript.average());
        return report;
    }

    private Map<String, Object> toJson(Student s) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", s.id());
        json.put("reference", s.reference());
        json.put("full_name", s.fullName());
        json.put("email", s.email());
        json.put("phone", s.phone());
        json.put("cohort", s.cohort());
        return json;
    }

    private Map<String, Object> toJson(TranscriptService.Line line) {
        var exercise = line.exercise();
        var submission = line.submission();
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("exercise", exercise.title());
        json.put("deadline", exercise.deadline());
        if (exercise.timed()) {
            json.put("durationMinutes", exercise.durationMinutes());
        }
        if (submission != null) {
            json.put("submittedAt", submission.submittedAt());
            json.put("late", exercise.lateAt(submission.submittedAt()));
        }
        if (line.timeUsedMinutes() != null) {
            json.put("timeUsedMinutes", line.timeUsedMinutes());
        }
        json.put("status", label(line.status()));
        json.put("grade", line.grade());
        if (line.status() == TranscriptService.Status.GRADED) {
            json.put("feedback", submission.feedback());
        }
        return json;
    }

    private String label(TranscriptService.Status status) {
        return switch (status) {
            case NOT_SUBMITTED -> "NON RENDU";
            case TO_SUBMIT -> "À RENDRE";
            case PENDING -> "EN ATTENTE DE CORRECTION";
            case GRADED -> "CORRIGÉ";
        };
    }
}
