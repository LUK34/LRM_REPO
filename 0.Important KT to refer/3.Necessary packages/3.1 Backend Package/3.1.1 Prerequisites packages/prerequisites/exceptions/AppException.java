package kw.kng.prerequisites.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value= HttpStatus.BAD_REQUEST)
public class AppException extends RuntimeException
{
	private String message;
	
	public AppException(String message)
	{
		super(message);
	}
	
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   A general "the request is wrong" business exception. @ResponseStatus(BAD_REQUEST) tells Spring MVC
 *   to answer HTTP 400 when this exception leaves a controller.
 *
 * IMPORTANT BEHAVIOUR (read before using)
 *   GlobalExceptionHandler in this package has a catch-all @ExceptionHandler(Exception.class). Handlers
 *   in a @RestControllerAdvice win over @ResponseStatus, so in a project that uses that handler an
 *   AppException is answered as 500 "Internal Server Error", not 400.
 *   For a 400 in such projects, prefer BadRequestException (handled explicitly), or make
 *   AppException extend BadRequestException.
 *
 * NOTES
 *   - It extends RuntimeException (an unchecked exception), so methods do not have to declare it with
 *     "throws" and Spring rolls back @Transactional methods when it is thrown.
 *   - The private "message" field is never used: the message is stored by super(message) in
 *     RuntimeException and read with getMessage(). The field can be removed safely.
 */
