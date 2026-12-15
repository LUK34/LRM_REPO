package kw.kng.prerequisites.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.jspecify.annotations.NonNull;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts every error into an RFC 7807 {@link ProblemDetail}:
 * 400 validation / bad input, 403, 404, 409 and 500. Stack traces and SQL details are never
 * returned to the client; unexpected errors are logged server side.
 * <p>
 * Universal: needs only Spring Web MVC, so it works in projects with or without Spring Security.
 * A project that uses Spring Security adds its own higher-priority advice for 401 / 403
 * (see kw.kng.itehs.exceptions.SecurityExceptionHandler) and reuses {@link #problem}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ------------------------------------------------------------------------------------- 400

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(@NonNull MethodArgumentNotValidException ex,
                                                                  @NonNull HttpHeaders headers,
                                                                  @NonNull HttpStatusCode status,
                                                                  @NonNull WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Validation Error",
                "One or more fields are invalid", null);
        detail.setProperty("fieldErrors", fieldErrors);
        return ResponseEntity.badRequest().body(detail);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(@NonNull HandlerMethodValidationException ex,
                                                                            @NonNull HttpHeaders headers,
                                                                            @NonNull HttpStatusCode status,
                                                                            @NonNull WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(result -> {
            String name = result.getMethodParameter().getParameterName();
            result.getResolvableErrors().forEach(error ->
                    fieldErrors.putIfAbsent(name == null ? "parameter" : name, error.getDefaultMessage()));
        });
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Validation Error",
                "One or more request parameters are invalid", null);
        detail.setProperty("fieldErrors", fieldErrors);
        return ResponseEntity.badRequest().body(detail);
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequest(BadRequestException ex, HttpServletRequest request) {
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
        if (!ex.getFieldErrors().isEmpty()) {
            detail.setProperty("fieldErrors", ex.getFieldErrors());
        }
        return detail;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Bad Request",
                "Parameter '" + ex.getName() + "' has an invalid value", request);
    }

    // ------------------------------------------------------------------------------------- 403

    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail handleForbidden(ForbiddenException ex, HttpServletRequest request) {
        return problem(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request);
    }

    // ------------------------------------------------------------------------------------- 404 / 409

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation at {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Conflict",
                "The change conflicts with existing data: a duplicate value, or the record is still referenced by other records",
                request);
    }

    // ------------------------------------------------------------------------------------- 500

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled error at {} {}", request.getMethod(), request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "An unexpected error occurred. Please try again or contact support.", request);
    }

    // -------------------------------------------------------------------------------------

    public static ProblemDetail problem(HttpStatus status, String title, String message, HttpServletRequest request) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, message);
        detail.setTitle(title);
        if (request != null) {
            detail.setInstance(URI.create(request.getRequestURI()));
        }
        detail.setProperty("timestamp", Instant.now());
        return detail;
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   The single place that turns exceptions into HTTP error responses for every REST controller, so
 *   controllers and services can simply throw and never build error responses themselves. Every error
 *   uses the standard RFC 7807 "problem details" JSON (Spring's ProblemDetail):
 *       { "type": "about:blank", "title": "Not Found", "status": 404,
 *         "detail": "Application with id 7 was not found", "instance": "/itehs_app_setup_rest/details/7",
 *         "timestamp": "2026-12-15T10:15:30Z" }
 *
 * EXCEPTION TO STATUS MAP
 *   MethodArgumentNotValidException (@Valid body)         -> 400 + fieldErrors
 *   HandlerMethodValidationException (@Valid parameters)  -> 400 + fieldErrors
 *   BadRequestException                                   -> 400 (+ fieldErrors when given)
 *   MethodArgumentTypeMismatchException (?id=abc)         -> 400
 *   ForbiddenException                                    -> 403
 *   ResourceNotFoundException                             -> 404
 *   ConflictException, DataIntegrityViolationException    -> 409
 *   any other Exception                                   -> 500, logged with stack trace on the server
 *
 * HOW IT WORKS
 *   - @RestControllerAdvice = a global @ControllerAdvice whose handler results are written as JSON.
 *   - Each @ExceptionHandler method handles its exception type; Spring picks the most specific match.
 *   - It extends ResponseEntityExceptionHandler, Spring's base class that already handles Spring MVC's
 *     own exceptions (unsupported media type, missing parameter ...) in ProblemDetail format. Two of its
 *     methods are overridden (@Override) to add the "fieldErrors" map the frontend shows under fields.
 *   - problem(...) is public static so project-specific handlers can build the same format.
 *
 * SECURITY NOTES
 *   - Stack traces, SQL and constraint names are never sent to the client; the 500 and 409 handlers
 *     return fixed messages and log the details server-side only.
 *   - 401/403 from Spring Security are NOT handled here (this keeps the package free of Spring Security).
 *     A project that uses Spring Security adds its own @RestControllerAdvice with higher precedence
 *     (@Order(Ordered.HIGHEST_PRECEDENCE)), for example kw.kng.itehs.exceptions.SecurityExceptionHandler;
 *     otherwise the catch-all handler here would turn those errors into 500.
 *
 * PITFALL
 *   Exceptions marked only with @ResponseStatus (AppException, EmailAlreadyExistException) are caught by
 *   the catch-all handler and become 500. Use the exception types listed above instead.
 */
