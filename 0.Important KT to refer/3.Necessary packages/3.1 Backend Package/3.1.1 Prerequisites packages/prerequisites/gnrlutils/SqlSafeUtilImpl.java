package kw.kng.prerequisites.gnrlutils;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class SqlSafeUtilImpl implements SqlSafeUtil 
{

	@Override
    public String like(String value)
	{


        return value != null ? "%" + value.trim() + "%" : null;
    }

	@Override
	public String inClause(List<?> list) 
	{


		 return (list != null && !list.isEmpty()) ?  String.join(",", Collections.nCopies(list.size(), "?")) : "";
	}

}
