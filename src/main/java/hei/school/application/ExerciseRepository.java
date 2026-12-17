package hei.school.application;

import java.util.List;
import java.util.Optional;

import hei.school.domain.Exercise;

public interface ExerciseRepository {

    List<Exercise> findAll();

    Optional<Exercise> findById(long id);

    Exercise save(Exercise exercise);
}
