package kw.kng.structured;

import java.util.List;


														/* CODE 3 */
public record CourseSummary(
		String title,
		String level,
		List<String> learningObjectives,
		int estimatedHours
		) 
{
	
}

