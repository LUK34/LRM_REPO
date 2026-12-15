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
