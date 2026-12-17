package hei.school.application;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

public interface ExerciseStartRepository {

    Optional<LocalDateTime> find(long exerciseId, long studentId);

    Map<Long, LocalDateTime> findByStudent(long studentId);

    void save(long exerciseId, long studentId, LocalDateTime startedAt);
}
