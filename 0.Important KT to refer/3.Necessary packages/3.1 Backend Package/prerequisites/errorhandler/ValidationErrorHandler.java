package kw.kng.prerequisites.errorhandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;

@Component
public class ValidationErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(ValidationErrorHandler.class);

    public void handleErrors(BindingResult result) {
        if (result.hasErrors()) {
            log.warn("Validation errors occurred: {}", result.getErrorCount());
            result.getFieldErrors().forEach(error ->
                log.warn("Field: {}, code: {}", error.getField(), error.getCode()));
            result.getGlobalErrors().forEach(error ->
                log.warn("Object: {}, code: {}", error.getObjectName(), error.getCode()));
        }
    }
}
