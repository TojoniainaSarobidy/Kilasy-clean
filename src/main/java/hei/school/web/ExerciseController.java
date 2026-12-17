package hei.school.web;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.BusinessException;
import hei.school.application.BusinessException.Reason;
import hei.school.application.ExerciseService;
import hei.school.application.TimerService;
import hei.school.domain.Exercise;

@RestController
public class ExerciseController {

    private final ExerciseService exercises;
    private final TimerService timers;

    public ExerciseController(ExerciseService exercises, TimerService timers) {
        this.exercises = exercises;
        this.timers = timers;
    }

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return exercises.list();
    }

    @GetMapping("/exercises/{id}")
    public Exercise get(@PathVariable long id) {
        return exercises.get(id);
    }

    @PostMapping("/exercises")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        Exercise created = exercises.create(toDraft(body));
        Map<String, Object> result = new HashMap<>();
        result.put("id", created.id());
        result.put("title", created.title());
        result.put("maxPoints", created.maxPoints());
        result.put("deadline", created.deadline());
        result.put("durationMinutes", created.durationMinutes());
        return ResponseEntity.status(201).body(result);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<Map<String, Object>> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        long studentId = Requests.requiredNumber(body, "studentId").longValue();
        TimerService.Timer timer = timers.start(id, studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", id);
        result.put("studentId", studentId);
        result.put("startedAt", timer.startedAt());
        result.put("durationMinutes", timer.durationMinutes());
        result.put("endsAt", timer.endsAt());
        return ResponseEntity.status(timer.created() ? 201 : 200).body(result);
    }

    private Exercise toDraft(Map<String, Object> body) {
        Number duration = (Number) body.get("durationMinutes");
        Number maxPoints = (Number) body.get("maxPoints");
        Number teacherId = (Number) body.get("teacherId");
        return new Exercise(null,
                teacherId == null ? 1L : teacherId.longValue(),
                (String) body.get("title"),
                (String) body.get("description"),
                maxPoints == null ? 20 : maxPoints.doubleValue(),
                parseDate((String) body.get("deadline")),
                duration == null ? null : duration.intValue());
    }

    private LocalDate parseDate(String value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new BusinessException(Reason.INVALID, "L'échéance doit être au format AAAA-MM-JJ");
        }
    }
}
