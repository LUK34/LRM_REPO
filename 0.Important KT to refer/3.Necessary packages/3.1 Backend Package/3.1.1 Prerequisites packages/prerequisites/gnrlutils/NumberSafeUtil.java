package kw.kng.prerequisites.gnrlutils;

public interface NumberSafeUtil
{
	Long defaultIfNull(Long value, Long def);
	Integer defaultIfNull(Integer value, Integer def);
	boolean isPositive(Number num);

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for null-safe number helpers. Implemented by NumberSafeUtilImpl.
 *
 * METHODS
 *   defaultIfNull(value, def) returns value, or def when value is null (overloaded for Long and Integer).
 *   isPositive(num)           true only when num is not null and greater than 0.
 *
 * OVERLOADING EXPLAINED
 *   Two methods share the name defaultIfNull but take different parameter types (Long / Integer);
 *   the compiler picks the right one from the argument types. Mixing types, for example
 *   defaultIfNull(someLong, 0), does not compile: write 0L for a Long.
 */
