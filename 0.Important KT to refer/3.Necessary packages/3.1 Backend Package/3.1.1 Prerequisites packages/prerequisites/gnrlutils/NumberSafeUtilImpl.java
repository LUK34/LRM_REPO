package kw.kng.prerequisites.gnrlutils;

import org.springframework.stereotype.Service;

@Service
public class NumberSafeUtilImpl implements NumberSafeUtil
{

	@Override
	public Long defaultIfNull(Long value, Long def) 
	{


		return value != null ? value : def;
	}

	@Override
	public Integer defaultIfNull(Integer value, Integer def) {


		return value != null ? value : def;
	}

	@Override
	public boolean isPositive(Number num) 
	{


		return num != null && num.longValue() > 0;
	}

}
