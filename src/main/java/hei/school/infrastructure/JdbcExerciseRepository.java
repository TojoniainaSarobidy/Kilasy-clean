package hei.school.infrastructure;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.application.ExerciseRepository;
import hei.school.domain.Exercise;

@Repository
public class JdbcExerciseRepository implements ExerciseRepository {

    private final JdbcTemplate jdbc;

    public JdbcExerciseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Exercise> findAll() {
        return jdbc.query("SELECT * FROM exercise ORDER BY deadline", RowMappers.EXERCISE);
    }

    @Override
    public Optional<Exercise> findById(long id) {
        return jdbc.query("SELECT * FROM exercise WHERE id = ?", RowMappers.EXERCISE, id).stream().findFirst();
    }

    @Override
    public Exercise save(Exercise e) {
        Long id = jdbc.queryForObject(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) "
                        + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id",
                Long.class, e.teacherId(), e.title(), e.description(), e.maxPoints(),
                e.deadline() == null ? null : Date.valueOf(e.deadline()), e.durationMinutes());
        return new Exercise(id, e.teacherId(), e.title(), e.description(), e.maxPoints(),
                e.deadline(), e.durationMinutes());
    }
}
