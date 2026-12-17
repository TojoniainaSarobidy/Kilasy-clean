package hei.school.application;

import java.util.List;
import java.util.Optional;

import hei.school.domain.Submission;
import hei.school.domain.SubmissionContext;

public interface SubmissionRepository {

    boolean exists(long exerciseId, long studentId);

    Submission save(Submission submission);

    Optional<SubmissionContext> findById(long id);

    List<Submission> findByStudent(long studentId);

    List<SubmissionContext> findAll();

    void saveGrade(long id, double points, String feedback);
}
