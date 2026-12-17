package hei.school.infrastructure;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.application.ExerciseRepository;
import hei.school.application.StudentRepository;
import hei.school.application.SubmissionRepository;
import hei.school.domain.Submission;
import hei.school.domain.SubmissionContext;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    private final JdbcTemplate jdbc;
    private final ExerciseRepository exercises;
    private final StudentRepository students;

    public JdbcSubmissionRepository(JdbcTemplate jdbc, ExerciseRepository exercises, StudentRepository students) {
        this.jdbc = jdbc;
        this.exercises = exercises;
        this.students = students;
    }

    @Override
    public boolean exists(long exerciseId, long studentId) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?",
                Integer.class, exerciseId, studentId);
        return count != null && count > 0;
    }

    @Override
    public Submission save(Submission s) {
        Long id = jdbc.queryForObject(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) "
                        + "VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class, s.exerciseId(), s.studentId(), s.content(), s.repoUrl(),
                Timestamp.valueOf(s.submittedAt()));
        return new Submission(id, s.exerciseId(), s.studentId(), s.content(), s.repoUrl(),
                s.submittedAt(), null, null);
    }

    @Override
    public Optional<SubmissionContext> findById(long id) {
        return jdbc.query("SELECT * FROM submission WHERE id = ?", RowMappers.SUBMISSION, id)
                .stream().findFirst().map(this::withContext);
    }

    @Override
    public List<Submission> findByStudent(long studentId) {
        return jdbc.query("SELECT * FROM submission WHERE student_id = ?", RowMappers.SUBMISSION, studentId);
    }

    @Override
    public List<SubmissionContext> findAll() {
        return jdbc.query("SELECT s.* FROM submission s JOIN student st ON st.id = s.student_id "
                        + "JOIN exercise e ON e.id = s.exercise_id ORDER BY st.full_name, e.deadline",
                RowMappers.SUBMISSION).stream().map(this::withContext).toList();
    }

    @Override
    public void saveGrade(long id, double points, String feedback) {
        jdbc.update("UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                points, feedback, id);
    }

    private SubmissionContext withContext(Submission s) {
        return new SubmissionContext(s,
                exercises.findById(s.exerciseId()).orElseThrow(),
                students.findById(s.studentId()).orElseThrow());
    }
}
