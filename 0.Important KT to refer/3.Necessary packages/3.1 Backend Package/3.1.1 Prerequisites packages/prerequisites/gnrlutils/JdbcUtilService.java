package kw.kng.prerequisites.gnrlutils;

import java.sql.ResultSet;

public interface JdbcUtilService 
{
	String getString(ResultSet rs, String column);
	Long getLong(ResultSet rs, String column);
	Integer getInt(ResultSet rs, String column);

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for reading columns from a JDBC ResultSet safely: String values trimmed, and numeric
 *   columns returned as null (not 0) when the database value is NULL. Implemented by JdbcUtilServiceImpl.
 *
 * THE NULL TRAP THIS SOLVES
 *   rs.getLong("ID") returns 0 when the column is NULL, so "no value" and "zero" look the same.
 *   These methods return Long / Integer objects, which can be null, to keep that difference.
 *
 * HOW TO USE
 *       Long officeId = jdbcUtil.getLong(rs, "OFFICE_ID");   // null when the column is NULL
 *       String name   = jdbcUtil.getString(rs, "NAME_EN");   // trimmed, or null
 */
