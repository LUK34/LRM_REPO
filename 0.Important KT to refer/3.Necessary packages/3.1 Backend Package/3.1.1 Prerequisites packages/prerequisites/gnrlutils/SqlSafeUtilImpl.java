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


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of SqlSafeUtil (Spring @Service bean).
 *
 * HOW TO USE
 *   LIKE search (the value is a PARAMETER, never part of the SQL text):
 *       sql.append(" AND UPPER(NAME_EN) LIKE UPPER(:kw) ");
 *       params.addValue("kw", sqlSafe.like(keyword));
 *   IN clause with JdbcTemplate (positional ? parameters):
 *       String sql = "SELECT * FROM T WHERE ID IN (" + sqlSafe.inClause(ids) + ")";
 *       jdbcTemplate.query(sql, rowMapper, ids.toArray());
 *
 * NOTES FOR DEVELOPERS
 *   - inClause(empty list) returns "", which makes "IN ()" invalid SQL: check for an empty list first.
 *   - With NamedParameterJdbcTemplate you usually do not need inClause: "IN (:ids)" with a List value
 *     is expanded automatically.
 *   - like() does not escape % and _ typed by the user, so they act as wildcards. That is harmless for
 *     security (it is still a parameter) but can widen a search.
 *   - Collections.nCopies(n, "?") creates a list with n copies of "?"; String.join(",", ...) joins them.
 */
