package kw.kng.prerequisites.gnrlutils;

public interface StringSafeUtil 
{

	String safeTrim(String value);
	String normalizeSpaces(String value);
	String defaultIfNull(String value, String defaultVal);
	boolean hasText(String value);
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for null-safe String helpers. Implemented by StringSafeUtilImpl.
 *
 * METHODS
 *   safeTrim(value)            trims spaces, null stays null.
 *   normalizeSpaces(value)     collapses runs of whitespace into one space and trims: "  a   b " -> "a b".
 *   defaultIfNull(value, def)  returns def when value is null (an empty string is NOT replaced).
 *   hasText(value)             true when value contains at least one non-space character.
 *
 * HOW TO USE
 *       if (strings.hasText(dto.getKeyword())) { ... }
 *       entity.setNameEn(strings.normalizeSpaces(dto.getNameEn()));
 */
