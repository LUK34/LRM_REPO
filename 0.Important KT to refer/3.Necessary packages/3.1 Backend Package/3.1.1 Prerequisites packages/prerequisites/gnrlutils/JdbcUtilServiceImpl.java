package kw.kng.prerequisites.gnrlutils;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

@Service
public class JdbcUtilServiceImpl implements JdbcUtilService 
{

	@Override
	public String getString(ResultSet rs, String column) 
	{	

	    try 
	    {
            String val = rs.getString(column);

            return val != null ? val.trim() : null;
        } 
	    catch (SQLException e) 
	    {

            throw new RuntimeException("Error reading String column: " + column, e);
        }
	}

	@Override
	public Long getLong(ResultSet rs, String column) 
	{

		   try 
		   {
	            long val = rs.getLong(column);

	            return rs.wasNull() ? null : val;
	        } 
		   catch (SQLException e) 
		   {

	            throw new RuntimeException("Error reading Long column: " + column, e);
	        }
	}

	@Override
	public Integer getInt(ResultSet rs, String column) 
	{

		 try 
		 {
	            int val = rs.getInt(column);

	            return rs.wasNull() ? null : val;
	     } catch (SQLException e) 
		 {

	            throw new RuntimeException("Error reading Integer column: " + column, e);
	     }
	}
	

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of JdbcUtilService (Spring @Service bean).
 *
 * HOW IT WORKS
 *   - getLong / getInt first read the primitive value, then call rs.wasNull(), which reports whether
 *     the LAST value read was SQL NULL. wasNull() must be called immediately after the getXxx call.
 *   - getString trims spaces, useful for CHAR columns that the database pads with blanks.
 *   - SQLException (checked) is wrapped in a RuntimeException that names the column.
 *
 * NOTE
 *   Trimming changes the value. Do not use getString for passwords, hashes or values where leading or
 *   trailing spaces are meaningful.
 */
