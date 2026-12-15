package kw.kng.prerequisites.gnrlutils;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class DateUtilServiceImpl implements DateUtilService 
{

	@Override
	public LocalDate toLocalDate(ResultSet rs, String column)
	{

		try 
		{
	        Date date = rs.getDate(column);

	        return date != null ? date.toLocalDate() : null;
	        
	    } catch (SQLException e) 
		{

	    	throw new RuntimeException("Error reading DATE column: " + column, e);
	    }
		
	}

	@Override
	public LocalDateTime toLocalDateTime(ResultSet rs, String column) 
	{

		   try 
		   {
	            Timestamp ts = rs.getTimestamp(column);

	            return ts != null ? ts.toLocalDateTime() : null;
	        } 
		   catch (SQLException e) 
		   {

	            throw new RuntimeException("Error reading TIMESTAMP column: " + column, e);
	        }
	}

	@Override
	public String format(LocalDate date, String pattern) 
	{

		  return date != null ? date.format(DateTimeFormatter.ofPattern(pattern)): null;
		 
	}

	@Override
	public boolean isBeforeToday(LocalDate date) 
	{
		return date != null && date.isBefore(LocalDate.now());
	}

	@Override
	public boolean isAfterToday(LocalDate date) 
	{
		 return date != null && date.isAfter(LocalDate.now());
	}
	

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of DateUtilService (Spring @Service bean).
 *
 * HOW IT WORKS
 *   - rs.getDate / rs.getTimestamp return null for SQL NULL; the methods then return null instead of
 *     failing, so callers must expect null.
 *   - SQLException is a CHECKED exception (it must be caught or declared). It is wrapped in an
 *     unchecked RuntimeException with the column name, so RowMapper lambdas stay simple and the error
 *     message says which column failed.
 *   - format(...) uses DateTimeFormatter.ofPattern(pattern); patterns are case-sensitive:
 *     "dd/MM/yyyy" day/month/year, "MM" = month, "mm" = minutes, "yyyy" = year.
 *   - isBeforeToday / isAfterToday compare with LocalDate.now(), which uses the JVM's default time zone
 *     (see TimeZoneChecker). A null date returns false.
 *
 * NOTE FOR SENIORS
 *   DateTimeFormatter is immutable and thread-safe; for a fixed pattern used very often, keep it in a
 *   static final constant instead of calling ofPattern(...) on every call.
 */
