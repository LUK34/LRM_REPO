package kw.kng.prerequisites.gnrlutils;

import java.util.List;

public interface SqlSafeUtil 
{
	String like(String value);
	String inClause(List<?> list);

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for small helpers that build SAFE SQL fragments for NamedParameterJdbcTemplate /
 *   JdbcTemplate queries. Implemented by SqlSafeUtilImpl.
 *
 * METHODS
 *   like(value)     wraps a search text in % for a LIKE parameter:  "ali" -> "%ali%"
 *   inClause(list)  builds "?, ?, ?" placeholders for an IN (...) clause with one ? per element.
 *
 * SECURITY: WHY PLACEHOLDERS
 *   Never concatenate user input into SQL ("WHERE NAME = '" + name + "'"): that allows SQL injection.
 *   These helpers only build placeholders / parameter values; the database receives the values
 *   separately from the SQL text, so they can never change the query.
 */
