package kw.kng.prerequisites.gnrlutils;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CollectionSafeUtil 
{
	boolean isEmpty(Collection<?> col);
	<T> List<T> safeList(List<T> list);
	<K, V> Map<K, V> safeMap(Map<K, V> map);

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for null-safe collection helpers. Implemented by CollectionSafeUtilImpl.
 *
 * METHODS
 *   isEmpty(col)   true when the collection is null OR has no elements.
 *   safeList(list) returns the list, or an empty list when it is null, so a for-loop never fails.
 *   safeMap(map)   returns the map, or an empty map when it is null.
 *
 * GENERICS EXPLAINED
 *   <T> List<T> safeList(List<T> list) is a generic method: T is whatever element type the caller uses
 *   (String, AppDto ...), and the same type comes back, so no casting is needed.
 *   Collection<?> means "a collection of any element type"; the method only reads its size.
 *
 * HOW TO USE
 *       for (AppDto app : collections.safeList(response.getApps())) { ... }
 */
