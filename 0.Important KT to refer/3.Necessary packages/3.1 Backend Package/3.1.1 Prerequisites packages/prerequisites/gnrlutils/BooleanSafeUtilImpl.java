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
