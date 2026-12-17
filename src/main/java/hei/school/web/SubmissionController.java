package hei.school.web;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.GradingService;
import hei.school.application.SubmissionService;
import hei.school.domain.Exercise;
import hei.school.domain.GradePolicy;
import hei.school.domain.Submission;
import hei.school.domain.SubmissionContext;

@RestController
public class SubmissionController {

    private final SubmissionService submissions;
    private final GradingService grading;
    private final GradePolicy policy;

    public SubmissionController(SubmissionService submissions, GradingService grading, GradePolicy policy) {
        this.submissions = submissions;
        this.grading = grading;
        this.policy = policy;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<Map<String, Object>> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        long studentId = Requests.requiredNumber(body, "studentId").longValue();
        var receipt = submissions.submit(id, studentId, (String) body.get("content"), (String) body.get("repoUrl"));
        Map<String, Object> result = new HashMap<>();
        result.put("id", receipt.id());
        result.put("submittedAt", receipt.submittedAt());
        result.put("late", receipt.late());
        result.put("message", receipt.late() ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/submissions/{id}")
    public Map<String, Object> get(@PathVariable long id) {
        SubmissionContext context = submissions.get(id);
        Submission submission = context.submission();
        Exercise exercise = context.exercise();
        Map<String, Object> result = new HashMap<>();
        result.put("id", submission.id());
        result.put("exercise", exercise.title());
        result.put("studentId", submission.studentId());
        result.put("content", submission.content());
        result.put("repoUrl", submission.repoUrl());
        result.put("submittedAt", submission.submittedAt());
        result.put("late", exercise.lateAt(submission.submittedAt()));
        if (submission.graded()) {
            result.put("rawPoints", submission.rawPoints());
            result.put("grade", policy.gradeOutOf20(submission.rawPoints(), exercise, submission.submittedAt()));
            result.put("feedback", submission.feedback());
        }
        return result;
    }

    @PutMapping("/submissions/{id}/grade")
    public Map<String, Object> grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        double points = Requests.requiredNumber(body, "points").doubleValue();
        String feedback = (String) body.get("feedback");
        GradingService.Result graded = grading.grade(id, points, feedback);
        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("rawPoints", points);
        result.put("maxPoints", graded.maxPoints());
        result.put("grade", graded.grade());
        result.put("late", graded.late());
        result.put("feedback", feedback);
        return result;
    }
}
