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
