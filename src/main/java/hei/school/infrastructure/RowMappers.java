package hei.school.infrastructure;

import java.math.BigDecimal;
import java.sql.Date;

import org.springframework.jdbc.core.RowMapper;

import hei.school.domain.Exercise;
import hei.school.domain.Student;
import hei.school.domain.Submission;

final class RowMappers {

    static final RowMapper<Exercise> EXERCISE = (rs, i) -> {
        Date deadline = rs.getDate("deadline");
        int duration = rs.getInt("duration_minutes");
        Integer durationMinutes = rs.wasNull() ? null : duration;
        return new Exercise(rs.getLong("id"), rs.getLong("teacher_id"), rs.getString("title"),
                rs.getString("description"), rs.getDouble("max_points"),
                deadline == null ? null : deadline.toLocalDate(), durationMinutes);
    };

    static final RowMapper<Student> STUDENT = (rs, i) -> new Student(rs.getLong("id"),
            rs.getString("reference"), rs.getString("full_name"), rs.getString("email"),
            rs.getString("phone"), rs.getString("cohort"));

    static final RowMapper<Submission> SUBMISSION = (rs, i) -> {
        BigDecimal raw = rs.getBigDecimal("raw_points");
        return new Submission(rs.getLong("id"), rs.getLong("exercise_id"), rs.getLong("student_id"),
                rs.getString("content"), rs.getString("repo_url"),
                rs.getTimestamp("submitted_at").toLocalDateTime(),
                raw == null ? null : raw.doubleValue(), rs.getString("feedback"));
    };

    private RowMappers() {
    }
}
