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
