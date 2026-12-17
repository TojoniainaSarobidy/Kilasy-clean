package hei.school.infrastructure;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.application.StudentRepository;
import hei.school.domain.Student;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private final JdbcTemplate jdbc;

    public JdbcStudentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Student> findAll() {
        return jdbc.query("SELECT * FROM student ORDER BY full_name", RowMappers.STUDENT);
    }

    @Override
    public Optional<Student> findById(long id) {
        return jdbc.query("SELECT * FROM student WHERE id = ?", RowMappers.STUDENT, id).stream().findFirst();
    }
}
