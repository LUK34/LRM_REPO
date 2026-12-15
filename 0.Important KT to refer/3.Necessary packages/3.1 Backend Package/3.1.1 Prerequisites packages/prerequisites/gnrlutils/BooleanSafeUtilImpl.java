package kw.kng.prerequisites.gnrlutils;

import org.springframework.stereotype.Service;

@Service
public class BooleanSafeUtilImpl implements BooleanSafeUtil 
{

	@Override
	public boolean isTrue(Boolean value)
	{


		return Boolean.TRUE.equals(value);
	}

	@Override
	public boolean isFalse(Boolean value) 
	{


		return Boolean.FALSE.equals(value);
	}

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of BooleanSafeUtil. Registered as a Spring bean by @Service.
 *
 * HOW IT WORKS
 *   Boolean.TRUE.equals(value) is the classic null-safe idiom: equals(null) simply returns false, so
 *   there is no NullPointerException.
 *       isTrue(true)  -> true     isTrue(false)  -> false    isTrue(null)  -> false
 *       isFalse(false)-> true     isFalse(true)  -> false    isFalse(null) -> false
 *   Note that isTrue(null) and isFalse(null) are BOTH false: null means "unknown", which is neither.
 *
 * ALTERNATIVE
 *   Plain Java without a bean: Boolean.TRUE.equals(x), or java.util.Objects.equals(x, Boolean.TRUE).
 */
