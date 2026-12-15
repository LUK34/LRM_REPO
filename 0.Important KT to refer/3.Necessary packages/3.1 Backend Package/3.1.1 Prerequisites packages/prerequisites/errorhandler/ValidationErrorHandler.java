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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   A small helper that LOGS validation errors from a Spring BindingResult (field name and error code)
 *   so that rejected form / request data can be investigated from the log.
 *
 * HOW TO USE
 *   In a controller method that takes @Valid input followed by a BindingResult parameter:
 *       public String save(@Valid @ModelAttribute FormDto form, BindingResult result) {
 *           validationErrorHandler.handleErrors(result);
 *           if (result.hasErrors()) { ... }
 *       }
 *   When BindingResult is a parameter, Spring does NOT throw on validation errors; the controller must
 *   check result.hasErrors() itself. This helper only logs; it does not change the response.
 *
 * DESIGN NOTES
 *   - It logs the error CODE (for example NotBlank), never the rejected value, so passwords or personal
 *     data typed into a form do not end up in log files.
 *   - REST controllers in this project normally do not take a BindingResult: the invalid request
 *     throws MethodArgumentNotValidException and GlobalExceptionHandler answers 400 with fieldErrors.
 *   - @Component makes it a Spring bean, so it can be injected where needed.
 */
