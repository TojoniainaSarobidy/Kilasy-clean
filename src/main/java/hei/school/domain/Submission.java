package hei.school.domain;

import java.time.LocalDateTime;

public record Submission(Long id, long exerciseId, long studentId, String content, String repoUrl,
                         LocalDateTime submittedAt, Double rawPoints, String feedback) {

    public boolean graded() {
        return rawPoints != null;
    }
}
