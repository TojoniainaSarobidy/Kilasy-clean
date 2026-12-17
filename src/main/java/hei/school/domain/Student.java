package hei.school.domain;

public record Student(long id, String reference, String fullName, String email, String phone, String cohort) {

    public String firstName() {
        return fullName.split(" ")[0];
    }
}
