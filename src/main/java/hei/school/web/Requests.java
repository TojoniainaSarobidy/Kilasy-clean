package hei.school.web;

import java.util.Map;

import hei.school.application.BusinessException;
import hei.school.application.BusinessException.Reason;

final class Requests {

    static Number requiredNumber(Map<String, Object> body, String field) {
        Number value = (Number) body.get(field);
        if (value == null) {
            throw new BusinessException(Reason.INVALID, field + " est obligatoire");
        }
        return value;
    }

    private Requests() {
    }
}
