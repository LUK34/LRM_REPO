package kw.kng.prerequisites.gnrlutils;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface DateUtilService 
{
	LocalDate toLocalDate(ResultSet rs, String column);
	LocalDateTime toLocalDateTime(ResultSet rs, String column);
	String format(LocalDate date, String pattern);
	boolean isBeforeToday(LocalDate date);
	boolean isAfterToday(LocalDate date);

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for date helpers: reading DATE / TIMESTAMP columns from a JDBC ResultSet as java.time
 *   types, formatting dates, and comparing a date with today. Implemented by DateUtilServiceImpl.
 *
 * WHY java.time
 *   java.time.LocalDate / LocalDateTime (Java 8+) are immutable and thread-safe, unlike the old
 *   java.util.Date / java.sql.Date. Convert to them as early as possible and use only them in your code.
 *
 * HOW TO USE (in a JDBC RowMapper)
 *       LocalDate dob = dates.toLocalDate(rs, "DOB");
 *       String text   = dates.format(dob, "dd/MM/yyyy");
 *       boolean late  = dates.isBeforeToday(dueDate);
 */
