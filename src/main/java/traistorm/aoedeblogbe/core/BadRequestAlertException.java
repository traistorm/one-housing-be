package traistorm.aoedeblogbe.core;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.zalando.problem.AbstractThrowableProblem;
import org.zalando.problem.Status;
import traistorm.aoedeblogbe.constants.ErrorConstants;

import java.net.URI;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestAlertException extends AbstractThrowableProblem {
    private final String entityName;
    private final String errorKey;
    private final String message;

    public BadRequestAlertException(String defaultMessage, String entityName, String errorKey) {
        this(ErrorConstants.URI_DEFAULT, defaultMessage, entityName, errorKey);
    }

    public BadRequestAlertException(String entityName, String errorKey) {
        this("Something went wrong", entityName, errorKey);
    }

    public BadRequestAlertException(URI type, String defaultMessage, String entityName, String errorKey) {
        super(type, defaultMessage, Status.BAD_REQUEST);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.message = defaultMessage;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getErrorKey() {
        return errorKey;
    }

    public String getMessage() {
        return message;
    }
}
