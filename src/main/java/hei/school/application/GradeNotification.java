package hei.school.application;

import java.math.BigDecimal;

import hei.school.domain.Student;

public record GradeNotification(Student student, String exerciseTitle, BigDecimal grade, String feedback) {
}
