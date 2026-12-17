package hei.school.application;

import java.util.List;

import org.springframework.stereotype.Service;

import hei.school.application.BusinessException.Reason;
import hei.school.domain.Student;

@Service
public class StudentService {

    private final StudentRepository students;

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public List<Student> list() {
        return students.findAll();
    }

    public Student get(long id) {
        return students.findById(id)
                .orElseThrow(() -> new BusinessException(Reason.NOT_FOUND, "Étudiant introuvable"));
    }
}
