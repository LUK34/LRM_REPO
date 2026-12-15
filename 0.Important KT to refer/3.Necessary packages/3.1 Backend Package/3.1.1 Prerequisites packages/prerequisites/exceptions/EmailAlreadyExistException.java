package kw.kng.prerequisites.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value= HttpStatus.BAD_REQUEST)
public class EmailAlreadyExistException extends RuntimeException
{
private String message;
	
	public EmailAlreadyExistException(String message)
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
 *   Signals that an e-mail address is already registered. Marked @ResponseStatus(BAD_REQUEST), i.e. 400.
 *
 * IMPORTANT BEHAVIOUR
 *   Like AppException, it is NOT handled explicitly by GlobalExceptionHandler, whose catch-all
 *   Exception handler takes precedence over @ResponseStatus. In projects using that handler it is
 *   therefore answered with 500. For a "duplicate" situation, ConflictException (409) is the better fit:
 *       throw new ConflictException("The e-mail address is already registered");
 *
 * NOTES
 *   - The private "message" field is unused (getMessage() reads the value stored by super(message)).
 *   - Avoid revealing whether an e-mail exists on public screens such as "forgot password": that lets
 *     an attacker discover registered addresses.
 */
