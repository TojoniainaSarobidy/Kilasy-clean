package hei.school.application;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import hei.school.application.BusinessException.Reason;
import hei.school.domain.Exercise;
import hei.school.domain.GradePolicy;
import hei.school.domain.SubmissionContext;

@Service
public class GradingService {

    public record Result(BigDecimal grade, double maxPoints, boolean late) {
    }

    private static final Logger LOG = LoggerFactory.getLogger(GradingService.class);

    private final SubmissionService submissionService;
    private final SubmissionRepository submissions;
    private final GradePolicy policy;
    private final List<GradeNotifier> notifiers;

    public GradingService(SubmissionService submissionService, SubmissionRepository submissions,
                          GradePolicy policy, List<GradeNotifier> notifiers) {
        this.submissionService = submissionService;
        this.submissions = submissions;
        this.policy = policy;
        this.notifiers = notifiers;
    }

    public Result grade(long submissionId, double points, String feedback) {
        SubmissionContext context = submissionService.get(submissionId);
        Exercise exercise = context.exercise();
        if (!exercise.allows(points)) {
            throw new BusinessException(Reason.INVALID,
                    "Les points doivent être entre 0 et " + exercise.maxPoints());
        }
        submissions.saveGrade(submissionId, points, feedback);
        var submittedAt = context.submission().submittedAt();
        BigDecimal grade = policy.gradeOutOf20(points, exercise, submittedAt);
        notifyAllChannels(new GradeNotification(context.student(), exercise.title(), grade, feedback));
        return new Result(grade, exercise.maxPoints(), exercise.lateAt(submittedAt));
    }

    private void notifyAllChannels(GradeNotification notification) {
        for (GradeNotifier notifier : notifiers) {
            try {
                notifier.send(notification);
            } catch (RuntimeException e) {
                LOG.error("Notification impossible via {}", notifier.getClass().getSimpleName(), e);
            }
        }
    }
}
