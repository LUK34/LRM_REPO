package kw.kng.prerequisites.gnrlutils;

import org.springframework.stereotype.Service;

@Service
public class StringSafeUtilImpl implements StringSafeUtil 
{

	@Override
	public String safeTrim(String value) 
	{


		return value != null ? value.trim() : null;
	}

	@Override
	public String normalizeSpaces(String value)
	{


		return value != null ? value.replaceAll("\\s+", " ").trim() : null;
	}

	@Override
	public String defaultIfNull(String value, String defaultVal) 
	{


		return value != null ? value : defaultVal;
	}

	@Override
	public boolean hasText(String value) 
	{


		return value != null && !value.trim().isEmpty();
	}
	

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of StringSafeUtil (Spring @Service bean).
 *
 * HOW IT WORKS
 *   - normalizeSpaces uses the regular expression "\\s+" (in Java source, two backslashes = one in the
 *     regex), meaning "one or more whitespace characters": spaces, tabs and line breaks.
 *   - hasText trims and checks isEmpty(); Java 11+ also offers value.isBlank() for the same purpose.
 *
 * NOTE
 *   trim() only removes ASCII spaces and control characters; strip() (Java 11+) also removes Unicode
 *   spaces, which can appear in text pasted from Word or web pages, including Arabic text.
 */
