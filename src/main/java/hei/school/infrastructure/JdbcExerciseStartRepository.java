package hei.school.infrastructure;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Repository;

import hei.school.application.ExerciseStartRepository;

@Repository
public class JdbcExerciseStartRepository implements ExerciseStartRepository {

    private final JdbcTemplate jdbc;

    public JdbcExerciseStartRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<LocalDateTime> find(long exerciseId, long studentId) {
        return jdbc.query("SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?",
                (rs, i) -> rs.getTimestamp("started_at").toLocalDateTime(), exerciseId, studentId)
                .stream().findFirst();
    }

    @Override
    public Map<Long, LocalDateTime> findByStudent(long studentId) {
        Map<Long, LocalDateTime> starts = new HashMap<>();
        RowCallbackHandler collect = rs -> starts.put(rs.getLong("exercise_id"),
                rs.getTimestamp("started_at").toLocalDateTime());
        jdbc.query("SELECT exercise_id, started_at FROM exercise_start WHERE student_id = ?", collect, studentId);
        return starts;
    }

    @Override
    public void save(long exerciseId, long studentId, LocalDateTime startedAt) {
        jdbc.update("INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                exerciseId, studentId, Timestamp.valueOf(startedAt));
    }
}
