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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of NumberSafeUtil (Spring @Service bean).
 *
 * HOW IT WORKS
 *   - defaultIfNull uses the conditional operator:  value != null ? value : def
 *   - isPositive accepts any Number (Integer, Long, BigDecimal ...) and compares num.longValue() > 0.
 *
 * PITFALL
 *   longValue() drops decimals, so isPositive(new BigDecimal("0.5")) is FALSE (0.5 becomes 0).
 *   For decimal values compare with BigDecimal.signum() > 0 instead.
 *
 * PLAIN JAVA ALTERNATIVE
 *   java.util.Objects.requireNonNullElse(value, def) does the same as defaultIfNull without a bean.
 */
