package hei.school.application;

public class BusinessException extends RuntimeException {

    public enum Reason { INVALID, NOT_FOUND, CONFLICT, REFUSED }

    private final Reason reason;

    public BusinessException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
