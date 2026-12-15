package kw.kng.prerequisites.gnrlutils;

public interface BooleanSafeUtil 
{
	boolean isTrue(Boolean value);
	boolean isFalse(Boolean value);

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract (interface) for null-safe checks on Boolean objects. Implemented by BooleanSafeUtilImpl.
 *
 * WHY "NULL-SAFE"
 *   A Boolean object (capital B) can be true, false OR null. Writing  if (flag)  with a null Boolean
 *   throws NullPointerException (Java unboxes it to a primitive boolean). These methods treat null as
 *   "not true" / "not false" instead of crashing.
 *
 * HOW TO USE
 *   Inject the interface (not the Impl class), then call it:
 *       private final BooleanSafeUtil booleans;      // constructor injection
 *       if (booleans.isTrue(dto.getActive())) { ... }
 *
 * WHY AN INTERFACE + Impl
 *   Code depends on the interface, so the implementation can be replaced or mocked in tests without
 *   changing callers. Spring injects the @Service implementation automatically.
 */
