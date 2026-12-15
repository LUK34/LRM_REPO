package kw.kng.prerequisites.gnrlutils;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class CollectionSafeUtilImpl implements CollectionSafeUtil 
{
	public boolean isEmpty(Collection<?> col)
	{


        return col == null || col.isEmpty();
    }

    public <T> List<T> safeList(List<T> list) 
    {


        return list != null ? list : Collections.emptyList();
    }

    public <K, V> Map<K, V> safeMap(Map<K, V> map) 
    {


        return map != null ? map : Collections.emptyMap();
    }

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of CollectionSafeUtil (Spring @Service bean).
 *
 * IMPORTANT DETAIL
 *   Collections.emptyList() / emptyMap() return shared IMMUTABLE objects. Reading them is fine, but
 *       collections.safeList(null).add(x)
 *   throws UnsupportedOperationException. If the caller needs to add elements, copy first:
 *       List<String> editable = new ArrayList<>(collections.safeList(list));
 *
 * NOTE FOR SENIORS
 *   The methods in this Impl have no @Override annotations (the other Impl classes have them). Adding
 *   @Override is good practice: the compiler then reports an error if the interface method changes.
 */
