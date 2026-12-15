package kw.kng.prerequisites.exceptions;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorDetails 
{
	private LocalDateTime timestamp;
	private String message;
	private String details;
	private String errorCode;
}

/*
Exception Handling:
-----------------------------

1. Handling exceptions in Spring Boot Rest APIs is typically done using the @ControllerAdvice and @ExceptionHandler annotations.

2. @ControllerAdvice enables global exception handling for controllers.

3. @ExceptionHandler defines methods to handle specific exceptions withing a controller or globally with @ControllerAdvice.

Development Steps:
----------------------------
1. Create custom exception named AccountException.

2.Using AccountException.

3. Create ErrorDetails class to hold error response.

4. Create GlobalExceptionHandler to handle specific exception as well as generic exceptions.


*/


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   A simple error body (timestamp, message, details, errorCode) used by older projects that returned
 *   their own error format. Lombok @Data generates getters, setters, equals, hashCode and toString;
 *   @AllArgsConstructor generates a constructor taking all four fields in declaration order.
 *
 * CURRENT STATUS
 *   The GlobalExceptionHandler of this package now returns the standard RFC 7807 "ProblemDetail" format
 *   (type, title, status, detail, instance, timestamp) which Spring supports natively. ErrorDetails is
 *   no longer used by it and is kept only for older code that still builds it.
 *
 * NOTE
 *   LocalDateTime has no time zone. For values sent to other systems prefer Instant or OffsetDateTime,
 *   which state the moment unambiguously.
 */
